import React from 'react';
import {
  Alert,
  AlertTitle,
  Snackbar,
  Stack,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Button,
} from '@mui/material';
import { useNotificationStore } from '../../store/useThemeStore';

export const NotificationToast: React.FC = () => {
  const { notifications, dismissNotification } = useNotificationStore();

  return (
    <Stack
      spacing={1}
      sx={{
        position: 'fixed',
        bottom: 24,
        right: 24,
        zIndex: 9999,
        maxWidth: 400,
        width: '100%',
      }}
    >
      {notifications.map((n) => (
        <Snackbar
          key={n.id}
          open={true}
          autoHideDuration={5000}
          onClose={() => dismissNotification(n.id)}
          anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
          style={{ position: 'relative' }}
        >
          <Alert
            severity={n.type}
            onClose={() => dismissNotification(n.id)}
            variant="filled"
            elevation={6}
            sx={{ width: '100%' }}
          >
            {n.title && <AlertTitle>{n.title}</AlertTitle>}
            {n.message}
          </Alert>
        </Snackbar>
      ))}
    </Stack>
  );
};

interface ConfirmModalProps {
  open: boolean;
  title: string;
  description: string;
  confirmText?: string;
  cancelText?: string;
  confirmColor?: 'primary' | 'error' | 'warning' | 'success';
  onConfirm: () => void;
  onCancel: () => void;
}

export const ConfirmModal: React.FC<ConfirmModalProps> = ({
  open,
  title,
  description,
  confirmText = 'Confirm',
  cancelText = 'Cancel',
  confirmColor = 'primary',
  onConfirm,
  onCancel,
}) => {
  return (
    <Dialog open={open} onClose={onCancel}>
      <DialogTitle sx={{ fontWeight: 700 }}>{title}</DialogTitle>
      <DialogContent>
        <DialogContentText>{description}</DialogContentText>
      </DialogContent>
      <DialogActions sx={{ px: 3, pb: 2 }}>
        <Button onClick={onCancel} color="inherit">
          {cancelText}
        </Button>
        <Button onClick={onConfirm} color={confirmColor} variant="contained" autoFocus>
          {confirmText}
        </Button>
      </DialogActions>
    </Dialog>
  );
};
