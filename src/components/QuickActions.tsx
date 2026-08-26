import React from 'react';
import { ArrowDownLeft, ArrowUpRight, ArrowLeftRight, MoreHorizontal } from 'lucide-react';

interface QuickActionsProps {
  onDeposit: () => void;
  onSend: () => void;
  onSwap: () => void;
  onMore: () => void;
}

export const QuickActions: React.FC<QuickActionsProps> = ({
  onDeposit,
  onSend,
  onSwap,
  onMore,
}) => {
  const actions = [
    {
      label: 'Deposit',
      icon: ArrowDownLeft,
      isPrimary: true,
      onClick: onDeposit,
      testTag: 'deposit_btn',
    },
    {
      label: 'Send',
      icon: ArrowUpRight,
      isPrimary: false,
      onClick: onSend,
      testTag: 'send_btn',
    },
    {
      label: 'Swap',
      icon: ArrowLeftRight,
      isPrimary: false,
      onClick: onSwap,
      testTag: 'swap_btn',
    },
    {
      label: 'More',
      icon: MoreHorizontal,
      isPrimary: false,
      onClick: onMore,
      testTag: 'more_btn',
    },
  ];

  return (
    <div className="grid grid-cols-4 gap-3 px-5 py-4">
      {actions.map((action) => {
        const Icon = action.icon;
        return (
          <button
            key={action.label}
            onClick={action.onClick}
            data-testid={action.testTag}
            className="flex flex-col items-center group focus:outline-none"
          >
            <div
              className={`w-14 h-14 rounded-full flex items-center justify-center transition-all duration-200 shadow-sm ${
                action.isPrimary
                  ? 'bg-slate-900 text-white shadow-slate-900/20 group-hover:bg-slate-800 group-hover:scale-105 active:scale-95'
                  : 'bg-white text-slate-800 border border-slate-200/90 group-hover:bg-slate-50 group-hover:border-slate-300 group-hover:scale-105 active:scale-95'
              }`}
            >
              <Icon className="w-6 h-6 stroke-[2.2]" />
            </div>
            <span className="text-xs font-semibold text-slate-800 mt-2">
              {action.label}
            </span>
          </button>
        );
      })}
    </div>
  );
};
