import React from 'react';
import { Box, Typography, Breadcrumbs, Link, Chip, Stack } from '@mui/material';
import NavigateNextIcon from '@mui/icons-material/NavigateNext';

interface BreadcrumbItem {
  label: string;
  href?: string;
}

interface PageHeaderProps {
  title: string;
  subtitle?: string;
  breadcrumbs?: BreadcrumbItem[];
  action?: React.ReactNode;
}

export const PageHeader: React.FC<PageHeaderProps> = ({
  title,
  subtitle,
  breadcrumbs,
  action,
}) => {
  return (
    <Box sx={{ mb: 3 }}>
      {breadcrumbs && breadcrumbs.length > 0 && (
        <Breadcrumbs
          separator={<NavigateNextIcon fontSize="small" />}
          aria-label="breadcrumb"
          sx={{ mb: 1 }}
        >
          {breadcrumbs.map((item, index) =>
            item.href ? (
              <Link key={index} underline="hover" color="inherit" href={item.href} sx={{ fontSize: '0.875rem' }}>
                {item.label}
              </Link>
            ) : (
              <Typography key={index} color="text.primary" sx={{ fontSize: '0.875rem', fontWeight: 500 }}>
                {item.label}
              </Typography>
            )
          )}
        </Breadcrumbs>
      )}

      <Stack direction={{ xs: 'column', sm: 'row' }} sx={{ justifyContent: 'space-between', alignItems: { xs: 'flex-start', sm: 'center' } }} spacing={2}>
        <Box>
          <Typography variant="h4" color="text.primary" sx={{ fontWeight: 700 }}>
            {title}
          </Typography>
          {subtitle && (
            <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
              {subtitle}
            </Typography>
          )}
        </Box>
        {action && <Box>{action}</Box>}
      </Stack>
    </Box>
  );
};

export type BadgeType = 
  | 'AVAILABLE' 
  | 'IN_MISSION' 
  | 'MAINTENANCE' 
  | 'OUT_OF_SERVICE'
  | 'ASSIGNED'
  | 'SUSPENDED'
  | 'ON_LEAVE'
  | 'INACTIVE'
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED'
  | 'CANCELLED'
  | 'COMPLETED'
  | 'PLANNED'
  | 'IN_PROGRESS'
  | 'SCHEDULED'
  | 'ROUTINE'
  | 'REPAIR'
  | 'INSPECTION';

interface StatusBadgeProps {
  status: BadgeType | string;
  size?: 'small' | 'medium';
}

export const StatusBadge: React.FC<StatusBadgeProps> = ({ status, size = 'small' }) => {
  const getColors = (s: string) => {
    switch (s) {
      case 'AVAILABLE':
      case 'APPROVED':
      case 'COMPLETED':
        return { bg: 'rgba(16, 185, 129, 0.12)', color: '#10b981', label: s.replace('_', ' ') };
      case 'IN_MISSION':
      case 'IN_PROGRESS':
      case 'ASSIGNED':
        return { bg: 'rgba(59, 130, 246, 0.12)', color: '#3b82f6', label: s.replace('_', ' ') };
      case 'PENDING':
      case 'PLANNED':
      case 'SCHEDULED':
      case 'ROUTINE':
        return { bg: 'rgba(245, 158, 11, 0.12)', color: '#f59e0b', label: s.replace('_', ' ') };
      case 'MAINTENANCE':
      case 'REPAIR':
      case 'INSPECTION':
      case 'ON_LEAVE':
        return { bg: 'rgba(6, 182, 212, 0.12)', color: '#06b6d4', label: s.replace('_', ' ') };
      case 'REJECTED':
      case 'CANCELLED':
      case 'OUT_OF_SERVICE':
      case 'SUSPENDED':
      case 'INACTIVE':
        return { bg: 'rgba(239, 68, 68, 0.12)', color: '#ef4444', label: s.replace('_', ' ') };
      default:
        return { bg: 'rgba(148, 163, 184, 0.12)', color: '#94a3b8', label: s };
    }
  };

  const { bg, color, label } = getColors(status);

  return (
    <Chip
      label={label}
      size={size}
      sx={{
        backgroundColor: bg,
        color: color,
        fontWeight: 600,
        fontSize: '0.75rem',
        borderRadius: '6px',
        border: `1px solid ${color}33`,
      }}
    />
  );
};
