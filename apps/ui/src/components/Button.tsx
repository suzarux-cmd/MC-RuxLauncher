import React from 'react';

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger' | 'icon';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  isActive?: boolean;
}

export function Button({
  children,
  variant = 'primary',
  size = 'md',
  loading = false,
  isActive = false,
  className = '',
  disabled = false,
  ...props
}: ButtonProps) {
  const base = 'transition-state focus-ring disabled:opacity-45 disabled:pointer-events-none';
  const variants: Record<string, string> = {
    primary: 'bg-accent text-accent-on hover:bg-accent-600 active:bg-accent-700 shadow-launch',
    secondary: 'bg-surface-2 border border-border-strong hover:bg-surface-3',
    ghost: 'hover:bg-surface-3',
    danger: 'bg-err text-white hover:bg-redstone-700',
    icon: 'w-10 h-10 hover:bg-surface-3 rounded-md flex items-center justify-center',
  };
  const sizes: Record<string, string> = {
    sm: 'px-3 py-1.5 text-label min-w-[88px] h-8',
    md: 'px-5 py-2 text-body min-w-[112px] h-10',
    lg: 'px-7 py-2.5 text-body-lg min-w-[140px] h-12',
  };

  return (
    <button
      className={`${base} ${variants[variant]} ${sizes[size]} ${isActive ? 'bg-surface-3' : ''} ${className}`}
      disabled={disabled || loading}
      {...props}
    >
      {loading ? (
        <svg className="w-4 h-4 animate-spin text-accent-on" fill="none" viewBox="0 0 24 24">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
          <path
            className="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
          ></path>
        </svg>
      ) : (
        children
      )}
    </button>
  );
}
