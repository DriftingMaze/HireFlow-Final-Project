import toast from 'react-hot-toast';

const DURATION = 4000;

const colors = {
  success: '#198754',
  error:   '#dc3545',
  info:    '#0d6efd',
  warning: '#ffc107',
};

const icons = {
  success: '✓',
  error:   '✕',
  info:    'ℹ',
  warning: '⚠',
};

const showToast = (message, type = 'info') => {
  toast.custom(
    (t) => (
      <div
        className="hf-toast"
        style={{ opacity: t.visible ? 1 : 0, transition: 'opacity 0.3s' }}
      >
        <div className="d-flex align-items-center gap-2">
          <span
            style={{
              width: 24, height: 24, borderRadius: '50%',
              background: colors[type], color: 'white',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              fontSize: 12, fontWeight: 'bold', flexShrink: 0,
            }}
          >
            {icons[type]}
          </span>
          <span style={{ fontSize: 14, color: '#333' }}>{message}</span>
        </div>
        <div
          className="hf-toast-bar"
          style={{
            background: colors[type],
            animationDuration: `${DURATION}ms`,
          }}
        />
      </div>
    ),
    { duration: DURATION }
  );
};

export const toastSuccess = (msg) => showToast(msg, 'success');
export const toastError   = (msg) => showToast(msg, 'error');
export const toastInfo    = (msg) => showToast(msg, 'info');

export default showToast;
