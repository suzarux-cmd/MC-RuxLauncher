use std::io::{BufRead, Write};
use std::process::{Command, Stdio};
use std::sync::Mutex;
use tauri::command;
use serde::{Deserialize, Serialize};

// ---------- JSON-RPC types ----------

#[derive(Debug, Serialize, Deserialize)]
struct JsonRpcRequest {
    jsonrpc: String,
    method: String,
    #[serde(skip_serializing_if = "Option::is_none")]
    params: Option<serde_json::Value>,
    #[serde(skip_serializing_if = "Option::is_none")]
    id: Option<serde_json::Value>,
}

#[derive(Debug, Serialize, Deserialize)]
struct JsonRpcResponse {
    jsonrpc: String,
    #[serde(skip_serializing_if = "Option::is_none")]
    result: Option<serde_json::Value>,
    #[serde(skip_serializing_if = "Option::is_none")]
    error: Option<JsonRpcError>,
    id: Option<serde_json::Value>,
}

#[derive(Debug, Serialize, Deserialize)]
struct JsonRpcError {
    code: i32,
    message: String,
    #[serde(skip_serializing_if = "Option::is_none")]
    data: Option<serde_json::Value>,
}

// ---------- Java core sidecar state ----------

struct JavaCore {
    child: Option<std::process::Child>,
    stdin_tx: Option<std::sync::mpsc::Sender<String>>,
}

impl JavaCore {
    fn new() -> Self {
        Self { child: None, stdin_tx: None }
    }

    fn start(&mut self) -> Result<(), String> {
        // Locate the built Java classes. In dev we look at ../build/classes relative to the UI app dir.
        // In production we look next to the executable.
        let classes_dir = if cfg!(debug_assertions) {
            std::env::current_dir()
                .ok()
                .and_then(|d| d.join("..").join("build").join("classes").to_str().map(|s| s.to_string()))
                .unwrap_or_else(|| "build/classes".to_string())
        } else {
            std::env::current_exe()
                .ok()
                .and_then(|e| {
                    e.parent()
                        .map(|p| p.join("build").join("classes").to_string_lossy().to_string())
                })
                .unwrap_or_else(|| "build/classes".to_string())
        };

        let mut cmd = Command::new("java");
        cmd.arg("-cp").arg(&classes_dir)
           .arg("com.mcrux.launcher.Main")
           .stdin(Stdio::piped())
           .stdout(Stdio::piped())
           .stderr(Stdio::piped());

        let mut child = cmd.spawn().map_err(|e| format!("failed to spawn java core: {}", e))?;

        let stdin_tx = {
            let stdin = child.stdin.take().ok_or("failed to take java stdin")?;
            let (tx, rx) = std::sync::mpsc::channel::<String>();
            std::thread::spawn(move || {
                let mut stdin = std::io::BufWriter::new(stdin);
                for msg in rx {
                    let _ = writeln!(stdin, "{}", msg);
                    let _ = stdin.flush();
                }
            });
            tx
        };

        // Read stdout in background (for async events from Java core)
        if let Some(stdout) = child.stdout.take() {
            std::thread::spawn(move || {
                let reader = std::io::BufReader::new(stdout);
                for line in reader.lines() {
                    if let Ok(line) = line {
                        // Forward stdout lines as events to the frontend via Tauri events
                        // (handled by the command caller via polling or event emission)
                        eprintln!("[java-core stdout] {}", line);
                    }
                }
            });
        }

        self.child = Some(child);
        self.stdin_tx = Some(stdin_tx);
        Ok(())
    }

    fn send(&self, msg: &str) -> Result<(), String> {
        match &self.stdin_tx {
            Some(tx) => tx.send(msg.to_string()).map_err(|e| format!("java core stdin send error: {}", e)),
            None => Err("java core not started".to_string()),
        }
    }

    fn stop(&mut self) {
        if let Some(tx) = self.stdin_tx.take() {
            let _ = tx.send("__QUIT__".to_string());
        }
        if let Some(mut child) = self.child.take() {
            let _ = child.kill();
        }
    }
}

static JAVA_CORE: Mutex<Option<JavaCore>> = Mutex::new(None);

// ---------- Tauri commands ----------

#[command]
fn ipc_send(method: String, params: Option<serde_json::Value>) -> Result<serde_json::Value, String> {
    let mut core = JAVA_CORE.lock().map_err(|e| e.to_string())?;

    if core.is_none() {
        let mut new_core = JavaCore::new();
        new_core.start()?;
        *core = Some(new_core);
    }

    let req = JsonRpcRequest {
        jsonrpc: "2.0".to_string(),
        method: method.clone(),
        params,
        id: Some(serde_json::Value::Number(1.into())),
    };

    let payload = serde_json::to_string(&req).map_err(|e| e.to_string())?;
    core.as_mut().unwrap().send(&payload)?;

    Ok(serde_json::json!({"status": "sent", "method": method}))
}

#[command]
fn java_core_start() -> Result<String, String> {
    let mut core = JAVA_CORE.lock().map_err(|e| e.to_string())?;
    if core.is_some() {
        return Ok("already running".to_string());
    }
    let mut new_core = JavaCore::new();
    new_core.start()?;
    *core = Some(new_core);
    Ok("started".to_string())
}

#[command]
fn java_core_stop() -> Result<String, String> {
    let mut core = JAVA_CORE.lock().map_err(|e| e.to_string())?;
    if let Some(mut c) = core.take() {
        c.stop();
    }
    Ok("stopped".to_string())
}

#[command]
fn get_app_info() -> serde_json::Value {
    serde_json::json!({
        "name": "MC-RuxLauncher",
        "version": "0.1-Legacy",
        "description": "Modern lightweight Minecraft launcher with offline accounts, modpack building, and Modrinth/CurseForge integration."
    })
}

fn main() {
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![
            ipc_send,
            java_core_start,
            java_core_stop,
            get_app_info,
        ])
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
