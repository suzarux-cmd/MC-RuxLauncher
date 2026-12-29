import React from 'react';
import { Button } from './Button';

interface ChipProps extends React.HTMLAttributes<HTMLSpanElement> {
  removable?: boolean;
  onRemove?: () => void;
  className?: string;
}

export function Chip({ children, removable, onRemove, className = '', ...props }: ChipProps) {
  return (
    <span
      className={`inline-flex items-center gap-1 px-2.5 py-1 bg-surface-2 border border-border-subtle rounded-full text-label text-text-2 ${className}`}
      {...props}
    >
      {children}
      {removable && onRemove && (
        <button
          onClick={(e) => { e.stopPropagation(); onRemove(); }}
          className="ml-1 p-1 hover:bg-surface-3 rounded-full text-text-3 transition-hover"
          aria-label="Remove chip"
        >
          <svg className="w-3 h-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      )}
    </span>
  );
}

interface BadgeProps extends React.HTMLAttributes<HTMLSpanElement> {
  variant?: 'default' | 'success' | 'warn' | 'error' | 'info';
  className?: string;
}

export function Badge({ children, variant = 'default', className = '', ...props }: BadgeProps) {
  const variants: Record<string, string> = {
    default: 'bg-surface-2 text-text-2 border border-border-subtle',
    success: 'bg-success/10 text-ok border border-success/20',
    warn: 'bg-warn/10 text-warn border border-warn/20',
    error: 'bg-err/10 text-err border border-err/20',
    info: 'bg-focus/10 text-focus border border-focus/20',
  };
  return (
    <span
      className={`inline-flex items-center gap-1 px-2 py-0.5 rounded text-caption font-medium ${variants[variant]} ${className}`}
      {...props}
    >
      {children}
    </span>
  );
}

interface AvatarProps extends React.ImgHTMLAttributes<HTMLImageElement> {
  size?: 'sm' | 'md' | 'lg' | 'xl';
  className?: string;
}

export function Avatar({ src, size = 'md', className = '', ...props }: AvatarProps) {
  const sizes: Record<string, string> = {
    sm: 'w-6 h-6',
    md: 'w-10 h-10',
    lg: 'w-12 h-12',
    xl: 'w-16 h-16',
  };
  return (
    <div className={`relative ${sizes[size]} ${className}`}>
      <img
        src={src}
        alt=""
        className="w-full h-full object-cover rounded-full bg-surface-2 border border-border-subtle"
        {...props}
      />
    </div>
  );
}

interface ProgressBarProps {
  value?: number; // 0-100, undefined = indeterminate
  className?: string;
}

export function ProgressBar({ value, className = '' }: ProgressBarProps) {
  return (
    <div className={`w-full h-2 bg-surface-2 rounded-full overflow-hidden ${className}`}>
      <div
        className="h-full bg-accent transition-state duration-300"
        style={{ width: value === undefined ? '0%' : `${value}%` }}
      />
      {value === undefined && (
        <div className="absolute inset-0 bg-accent-300/20 animate-[shimmer_2s_infinite] opacity-50" />
      )}
    </div>
  );
}

interface SkeletonProps extends React.HTMLAttributes<HTMLDivElement> {
  width?: string | number;
  height?: string | number;
  className?: string;
}

export function Skeleton({ width = '100%', height = '16px', className = '', ...props }: SkeletonProps) {
  return (
    <div
      className={`skeleton ${className}`}
      style={{ width, height }}
      {...props}
    />
  );
}

interface EmptyStateProps {
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
  icon?: React.ReactNode;
  className?: string;
}

export function EmptyState({ title, subtitle, action, icon, className = '' }: EmptyStateProps) {
  return (
    <div className={`flex flex-col items-center justify-center py-16 text-center ${className}`}>
      {icon && (
        <div className="w-16 h-16 bg-surface-2 rounded-full flex items-center justify-center mb-4 text-text-3">
          {icon}
        </div>
      )}
      <h3 className="text-h3 text-text-1 mb-2">{title}</h3>
      {subtitle && <p className="text-body text-text-2 mb-6 max-w-xs">{subtitle}</p>}
      {action && <div>{action}</div>}
    </div>
  );
}

interface ErrorStateProps {
  title: string;
  subtitle?: string;
  onRetry?: () => void;
  className?: string;
}

export function ErrorState({ title, subtitle, onRetry, className = '' }: ErrorStateProps) {
  return (
    <div className={`flex flex-col items-center justify-center py-12 text-center gap-3 ${className}`}>
      <svg className="w-12 h-12 text-err" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
      </svg>
      <h3 className="text-h3 text-text-1">{title}</h3>
      {subtitle && <p className="text-body text-text-2 max-w-xs">{subtitle}</p>}
      {onRetry && <Button variant="primary" onClick={onRetry}>{'Повторить'}</Button>}
    </div>
  );
}

interface SwitchProps {
  checked?: boolean;
  onChange?: (checked: boolean) => void;
  label?: string;
  className?: string;
}

export function Switch({ checked = false, onChange, label, className = '' }: SwitchProps) {
  return (
    <label className={`inline-flex items-center gap-3 cursor-pointer ${className}`}>
      <div className="relative w-8 h-4 bg-surface-2 rounded-full peer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-focus focus-visible:ring-offset-2">
        <span
          className={`pointer-events-none absolute inline-block w-3 h-3 rounded-full bg-surface shadow-sm transition-state ${
            checked ? 'translate-x-4 bg-accent' : 'translate-x-1 bg-text-3'
          }`}
        />
      </div>
      <input
        type="checkbox"
        checked={checked}
        onChange={(e) => onChange?.(e.target.checked)}
        className="sr-only peer"
      />
      {label && <span className="text-body text-text-1">{label}</span>}
    </label>
  );
}

interface CheckboxProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  className?: string;
}

export function Checkbox({ checked = false, onChange, label, className = '', ...props }: CheckboxProps) {
  return (
    <label className={`inline-flex items-center gap-2 cursor-pointer ${className}`}>
      <div
        className={`w-5 h-5 rounded-sm border border-border-strong rounded flex items-center justify-center cursor-pointer transition-state ${
          checked ? 'bg-accent border-accent' : ''
        }`}
      >
        {checked && (
          <svg className="w-3 h-3 text-accent-on" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="3" d="M5 13l4 4L19 7" />
          </svg>
        )}
      </div>
      <input type="checkbox" checked={checked} onChange={onChange} className="sr-only" {...props} />
      {label && <span className="text-body text-text-1">{label}</span>}
    </label>
  );
}

interface SearchInputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  placeholder?: string;
  onSearch?: (value: string) => void;
  className?: string;
}

export function SearchInput({ placeholder, onSearch, className = '', ...props }: SearchInputProps) {
  const [value, setValue] = React.useState('');
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSearch?.(value);
  };
  return (
    <form onSubmit={handleSubmit} className="relative w-full">
      <div className="relative">
        <input
          type="text"
          value={value}
          onChange={(e) => setValue(e.target.value)}
          placeholder={placeholder}
          className="w-full px-4 py-3 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus transition-state min-h-[44px]"
          {...props}
        />
      </div>
    </form>
  );
}

interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  options: { value: string; label: string }[];
  className?: string;
}

export function Select({ label, options, className = '', ...props }: SelectProps) {
  return (
    <div className="flex flex-col gap-1.5">
      {label && <span className="text-label text-text-2">{label}</span>}
      <select
        className="w-full px-3 py-2.5 bg-surface border border-border-strong rounded-control text-text-1 focus:outline-none focus:ring-2 focus:ring-focus transition-state"
        {...props}
      >
        {options.map((opt) => (
          <option key={opt.value} value={opt.value}>
            {opt.label}
          </option>
        ))}
      </select>
    </div>
  );
}

interface SegmentedControlProps {
  options: { value: string; label: string }[];
  value: string;
  onChange: (value: string) => void;
  className?: string;
}

export function SegmentedControl({ options, value, onChange, className = '' }: SegmentedControlProps) {  return (
    <div
      className={`inline-flex rounded-lg bg-surface-2 p-1 ${className}`}
      role="radiogroup"
    >
      {options.map((opt) => (
        <button
          key={opt.value}
          onClick={() => onChange(opt.value)}
          className={`px-3 py-1.5 text-sm text-label rounded-md transition-state ${
            opt.value === value ? 'bg-surface-3 text-text-1' : 'text-text-2 hover:text-text-1'
          }`}
          role="radio"
          aria-checked={opt.value === value}
        >
          {opt.label}
        </button>
      ))}
    </div>
  );
}

interface TabsProps {
  items: { id: string; label: string }[];
  activeId: string;
  onChange: (id: string) => void;
  className?: string;
}

export function Tabs({ items, activeId, onChange, className = '' }: TabsProps) {
  return (
    <div className={`flex border-b border-border-subtle mb-6 ${className}`}>
      {items.map((item) => (
        <button
          key={item.id}
          onClick={() => onChange(item.id)}
          className={`-mb-px border-b-2 px-4 py-2 text-label font-medium transition-state ${
            activeId === item.id
              ? 'border-accent text-text-1'
              : 'border-transparent text-text-2 hover:text-text-1 hover:border-border-subtle'
          }`}
        >
          {item.label}
        </button>
      ))}
    </div>
  );
}

interface TooltipProps {
  children: React.ReactNode;
  text: string;
}

export function Tooltip({ children, text }: TooltipProps) {
  const [visible, setVisible] = React.useState(false);
  return (
    <div
      onMouseEnter={() => setVisible(true)}
      onMouseLeave={() => setVisible(false)}
      className="relative inline-block"
    >
      {children}
      {visible && (
        <div className="absolute z-50 mt-1 px-2 py-1 bg-text-1 rounded text-text-3 text-xs whitespace-nowrap shadow-modal pointer-events-none">
          {text}
        </div>
      )}
    </div>
  );
}

interface ModalProps {
  isOpen: boolean;
  onClose: () => void;
  size?: 's' | 'm' | 'l' | 'xl';
  title?: string;
  children: React.ReactNode;
  className?: string;
}

export function Modal({ isOpen, onClose, size = 'm', title, children, className = '' }: ModalProps) {
  if (!isOpen) return null;
  const sizes: Record<string, string> = {
    s: 'max-w-[400px]',
    m: 'max-w-[520px]',
    l: 'max-w-[640px]',
    xl: 'max-w-[880px]',
  };
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center" onClick={onClose}>
      <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" onClick={onClose} />
      <div
        className={`relative bg-surface rounded-modal shadow-modal border border-border-strong w-full max-w-xs ${sizes[size]} m-4 ${className}`}
        onClick={(e) => e.stopPropagation()}
      >
        {title && (
          <div className="px-6 py-4 border-b border-border-subtle flex items-center justify-between">
            <h3 className="text-h3 text-text-1">{title}</h3>
            <button
              onClick={onClose}
              className="p-1 hover:bg-surface-2 rounded text-text-2 hover:text-text-1"
              aria-label="Close"
            >
              <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        )}
        <div className="p-6">{children}</div>
      </div>
    </div>
  );
}

interface DropdownProps {
  trigger: React.ReactNode;
  items: { label: string; onClick: () => void; danger?: boolean }[];
  className?: string;
}

export function Dropdown({ trigger, items, className = '' }: DropdownProps) {
  const [open, setOpen] = React.useState(false);
  return (
    <div className="relative inline-block">
      <button onClick={() => setOpen(!open)} className="p-1 hover:bg-surface-2 rounded text-text-2 hover:text-text-1">
        {trigger}
      </button>
      {open && (
        <div
          className="absolute z-50 mt-1 w-48 bg-surface border border-border-strong rounded-modal shadow-modal py-1"
          onClick={() => setOpen(false)}
        >
          {items.map((item, i) => (
            <button
              key={i}
              onClick={(e) => { e.stopPropagation(); item.onClick(); setOpen(false); }}
              className={`w-full text-left px-3 py-2 text-sm transition-state ${
                item.danger ? 'text-err hover:bg-err/10' : 'text-text-1 hover:bg-surface-2'
              }`}
            >
              {item.label}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

interface BannerProps {
  type: 'info' | 'success' | 'warn' | 'error';
  title: string;
  message?: string;
  onClose?: () => void;
  className?: string;
}

export function Banner({ type, title, message, onClose, className = '' }: BannerProps) {
  const styles: Record<string, string> = {
    info: 'bg-focus/10 text-focus border border-focus/20',
    success: 'bg-ok/10 text-ok border border-ok/20',
    warn: 'bg-warn/10 text-warn border border-warn/20',
    error: 'bg-err/10 text-err border border-err/20',
  };
  return (
    <div className={`flex items-start gap-3 px-4 py-3 rounded-control border ${styles[type]} ${className}`}>
      <div className="flex-shrink-0 mt-0.5">
        {type === 'info' && <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>}
        {type === 'success' && <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 13l4 4L19 7" /></svg>}
        {type === 'warn' && <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 16h-1v-4h-1m1-4h.01M7 20.4v-1D1 6 4 0 0 20.4v1" /></svg>}
        {type === 'error' && <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>}
      </div>
      <div>
        <div className="text-body font-medium">{title}</div>
        {message && <div className="text-body-sm text-text-2">{message}</div>}
      </div>
      {onClose && (
        <button onClick={onClose} className="ml-2 p-1 text-text-3 hover:text-text-1">
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      )}
    </div>
  );
}
