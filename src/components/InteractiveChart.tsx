import React, { useState, useRef } from 'react';
import { PricePoint } from '../types';
import { formatPrice } from '../services/cryptoService';

interface InteractiveChartProps {
  points: PricePoint[];
  currency?: string;
  height?: number;
  showLabels?: boolean;
}

export const InteractiveChart: React.FC<InteractiveChartProps> = ({
  points,
  currency = 'USD',
  height = 190,
  showLabels = true,
}) => {
  const [hoverIndex, setHoverIndex] = useState<number | null>(points.length > 0 ? Math.floor(points.length * 0.65) : null);
  const containerRef = useRef<HTMLDivElement>(null);

  if (!points || points.length === 0) {
    return (
      <div className="flex items-center justify-center h-44 text-slate-400 text-xs font-medium">
        No chart data available
      </div>
    );
  }

  const prices = points.map((p) => p.price);
  const minPrice = Math.min(...prices);
  const maxPrice = Math.max(...prices);
  const priceRange = maxPrice - minPrice || 1;

  // ViewBox dimensions for SVG
  const svgWidth = 400;
  const svgHeight = 160;
  const paddingTop = 20;
  const paddingBottom = 20;
  const availableHeight = svgHeight - paddingTop - paddingBottom;

  // Calculate coordinates
  const coords = points.map((p, idx) => {
    const x = (idx / (points.length - 1 || 1)) * svgWidth;
    const normalizedY = (p.price - minPrice) / priceRange;
    const y = svgHeight - paddingBottom - normalizedY * availableHeight;
    return { x, y, point: p };
  });

  // Create smooth Bezier curve path
  const createSmoothPath = () => {
    if (coords.length < 2) return '';
    let d = `M ${coords[0].x} ${coords[0].y}`;

    for (let i = 0; i < coords.length - 1; i++) {
      const p0 = coords[i];
      const p1 = coords[i + 1];
      const cp1x = p0.x + (p1.x - p0.x) / 2;
      const cp1y = p0.y;
      const cp2x = p0.x + (p1.x - p0.x) / 2;
      const cp2y = p1.y;
      d += ` C ${cp1x} ${cp1y}, ${cp2x} ${cp2y}, ${p1.x} ${p1.y}`;
    }
    return d;
  };

  const linePath = createSmoothPath();
  const areaPath = `${linePath} L ${coords[coords.length - 1].x} ${svgHeight} L ${coords[0].x} ${svgHeight} Z`;

  const activeCoord = hoverIndex !== null && coords[hoverIndex] ? coords[hoverIndex] : coords[coords.length - 1];

  const handlePointerMove = (clientX: number) => {
    if (!containerRef.current) return;
    const rect = containerRef.current.getBoundingClientRect();
    const relativeX = clientX - rect.left;
    const percent = Math.max(0, Math.min(1, relativeX / rect.width));
    const index = Math.round(percent * (points.length - 1));
    setHoverIndex(index);
  };

  return (
    <div className="w-full select-none" ref={containerRef}>
      {/* Chart Canvas */}
      <div
        className="relative cursor-crosshair touch-none"
        style={{ height: `${height}px` }}
        onMouseMove={(e) => handlePointerMove(e.clientX)}
        onTouchMove={(e) => {
          if (e.touches.length > 0) {
            handlePointerMove(e.touches[0].clientX);
          }
        }}
      >
        <svg
          viewBox={`0 0 ${svgWidth} ${svgHeight}`}
          className="w-full h-full overflow-visible"
          preserveAspectRatio="none"
        >
          <defs>
            {/* Area Gradient */}
            <linearGradient id="areaGradient" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#2563EB" stopOpacity="0.25" />
              <stop offset="60%" stopColor="#2563EB" stopOpacity="0.06" />
              <stop offset="100%" stopColor="#2563EB" stopOpacity="0.0" />
            </linearGradient>

            {/* Line Gradient */}
            <linearGradient id="lineGradient" x1="0" y1="0" x2="1" y2="0">
              <stop offset="0%" stopColor="#3B82F6" />
              <stop offset="100%" stopColor="#2563EB" />
            </linearGradient>
          </defs>

          {/* Horizontal Mid Reference Dashed Line */}
          <line
            x1="0"
            y1={svgHeight / 2}
            x2={svgWidth}
            y2={svgHeight / 2}
            stroke="#94A3B8"
            strokeWidth="1"
            strokeDasharray="6 6"
            strokeOpacity="0.3"
          />

          {/* Gradient Area Fill */}
          <path d={areaPath} fill="url(#areaGradient)" />

          {/* Smooth Line Stroke */}
          <path
            d={linePath}
            fill="none"
            stroke="url(#lineGradient)"
            strokeWidth="3"
            strokeLinecap="round"
            strokeLinejoin="round"
          />

          {/* Vertical Guide Line to Active Hover Point */}
          {activeCoord && (
            <>
              <line
                x1={activeCoord.x}
                y1={0}
                x2={activeCoord.x}
                y2={svgHeight}
                stroke="#2563EB"
                strokeWidth="1.5"
                strokeDasharray="4 4"
                strokeOpacity="0.5"
              />

              {/* Halo Circle */}
              <circle
                cx={activeCoord.x}
                cy={activeCoord.y}
                r="7"
                fill="#FFFFFF"
                stroke="#2563EB"
                strokeWidth="2.5"
                className="drop-shadow-md"
              />
              <circle
                cx={activeCoord.x}
                cy={activeCoord.y}
                r="3.5"
                fill="#2563EB"
              />
            </>
          )}
        </svg>

        {/* Dynamic Price Tooltip Callout */}
        {activeCoord && (
          <div
            className="absolute top-2 right-4 bg-blue-600 text-white text-xs font-bold px-2.5 py-1 rounded-full shadow-lg shadow-blue-500/25 flex items-center space-x-1 animate-in fade-in"
          >
            <span>{formatPrice(activeCoord.point.price, currency)}</span>
          </div>
        )}
      </div>

      {/* Day Labels Row */}
      {showLabels && (
        <div className="flex items-center justify-between px-2 pt-1">
          {points.map((p, idx) => {
            const isSelected = hoverIndex === idx;
            return (
              <button
                key={idx}
                onClick={() => setHoverIndex(idx)}
                className={`text-xs font-semibold px-2 py-0.5 rounded-md transition ${
                  isSelected
                    ? 'text-blue-600 bg-blue-50 font-bold'
                    : 'text-slate-400 hover:text-slate-600'
                }`}
              >
                {p.label}
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
};
