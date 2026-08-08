import api from '../../components/apiClient';

export const contractService = {

  download: (projectId) =>
    api.get(`/projects/${projectId}/contract`, { responseType: 'blob' }),
};

export function triggerContractDownload(blob, projectId) {
  const url = window.URL.createObjectURL(new Blob([blob]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', `contract-project-${projectId}.pdf`);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
