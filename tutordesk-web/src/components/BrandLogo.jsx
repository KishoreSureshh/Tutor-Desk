import { useId } from 'react';

export default function BrandLogo({ size = 32 }) {
  const gradId = useId();

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
      style={{ flexShrink: 0, display: 'block' }}
    >
      <defs>
        <linearGradient id={gradId} x1="6" y1="4" x2="58" y2="60" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#3B82F6" />
          <stop offset="55%" stopColor="#2563EB" />
          <stop offset="100%" stopColor="#1D4ED8" />
        </linearGradient>
      </defs>
      <rect x="2" y="2" width="60" height="60" rx="15" fill={`url(#${gradId})`} />
      <rect
        x="2.75"
        y="2.75"
        width="58.5"
        height="58.5"
        rx="14.25"
        stroke="#93C5FD"
        strokeOpacity="0.35"
        strokeWidth="1.5"
      />
      <path d="M32 12L53 21.5L32 31L11 21.5L32 12Z" fill="#FFFFFF" />
      <path
        d="M21 27.2V33.5C21 36.6 25.9 39 32 39C38.1 39 43 36.6 43 33.5V27.2L32 32.2L21 27.2Z"
        fill="#DBEAFE"
      />
      <path d="M49.5 23V32.5" stroke="#BFDBFE" strokeWidth="2.4" strokeLinecap="round" />
      <circle cx="49.5" cy="34.2" r="2.1" fill="#FFFFFF" />
      <path
        d="M13 40.8C18.5 39.2 25.6 40.3 31 43.8V52.5C25.6 49 18.5 47.9 13 49.5V40.8Z"
        fill="#FFFFFF"
      />
      <path
        d="M51 40.8C45.5 39.2 38.4 40.3 33 43.8V52.5C38.4 49 45.5 47.9 51 49.5V40.8Z"
        fill="#DBEAFE"
      />
    </svg>
  );
}
