import { useState } from 'react';

import { Button, Spinner } from 'react-bootstrap';
import { contractService, triggerContractDownload } from '../../features/contracts/Service';
import { toastError } from '../../utils/toast';

const ContractDownloadButton = ({ projectId, variant = 'outline-primary', className = '' }) => {
  const [loading, setLoading] = useState(false);

  const handleDownload = async () => {
    setLoading(true);
    try {
      const res = await contractService.download(projectId);
      triggerContractDownload(res.data, projectId);
    } catch (err) {
      toastError('Could not generate the contract. Make sure a freelancer is assigned.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Button variant={variant} className={className} onClick={handleDownload} disabled={loading}>
      {loading ? <Spinner animation="border" size="sm" className="me-1" /> : <i className="bi bi-file-earmark-pdf me-1" />}
      Download Contract
    </Button>
  );
};

export default ContractDownloadButton;
