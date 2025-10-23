import { useEffect, useState } from "react";
import "./Schedule.css";
import { api, ApiError } from "../../shared/api";

export default function Schedule() {
  const [schedules, setSchedules] = useState([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");
  const [selectedFile, setSelectedFile] = useState(null);
  const [description, setDescription] = useState("");

  async function loadSchedules() {
    try {
      setLoading(true);
      setError("");

      const response = await api("/schedules");
      setSchedules(response || []);

    } catch (e) {
      console.error("Error loading schedules:", e);
      setError(e.message || "Failed to load schedules");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadSchedules();
  }, []);

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    if (file) {
      // Validate file type
      const allowedTypes = ['application/pdf', 'image/jpeg', 'image/png', 'image/jpg', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
      if (!allowedTypes.includes(file.type)) {
        alert('Please select a valid file type (PDF, DOC, DOCX, JPG, PNG)');
        return;
      }

      // Validate file size (10MB max)
      if (file.size > 10 * 1024 * 1024) {
        alert('File size must be less than 10MB');
        return;
      }

      setSelectedFile(file);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      alert('Please select a file to upload');
      return;
    }

    try {
      setUploading(true);
      setError("");

      const formData = new FormData();
      formData.append('file', selectedFile);
      if (description.trim()) {
        formData.append('description', description.trim());
      }

      await api("/schedules/upload", {
        method: 'POST',
        body: formData,
        headers: {} // Let browser set content-type for FormData
      });

      alert('Schedule uploaded successfully!');
      setSelectedFile(null);
      setDescription("");
      // Reset file input
      document.getElementById('file-input').value = '';
      // Reload schedules
      loadSchedules();

    } catch (e) {
      console.error("Upload failed:", e);
      setError(e.message || 'Failed to upload schedule');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (scheduleId) => {
    if (!confirm('Are you sure you want to delete this schedule?')) {
      return;
    }

    try {
      await api(`/schedules/${scheduleId}`, {
        method: 'DELETE'
      });

      alert('Schedule deleted successfully!');
      loadSchedules();

    } catch (e) {
      console.error("Delete failed:", e);
      alert(e.message || 'Failed to delete schedule');
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString();
  };

  const getFileIcon = (fileType) => {
    if (fileType?.includes('pdf')) return '📄';
    if (fileType?.includes('word') || fileType?.includes('document')) return '📝';
    if (fileType?.includes('image')) return '🖼️';
    return '📎';
  };

  return (
    <div className="schedule">
      <div className="schedule__header">
        <h1 className="schedule__title">Study Schedules</h1>
        <p className="schedule__subtitle">
          Upload and manage your study schedules for better organization
        </p>
      </div>

      {error && (
        <div className="schedule__error">
          {error}
        </div>
      )}

      {/* Upload Section */}
      <div className="schedule__upload">
        <h2 className="schedule__sectionTitle">Upload New Schedule</h2>
        <div className="upload__form">
          <div className="upload__field">
            <label className="upload__label">Select File</label>
            <input
              id="file-input"
              type="file"
              className="upload__input"
              accept=".pdf,.doc,.docx,.jpg,.jpeg,.png"
              onChange={handleFileSelect}
            />
            <small className="upload__hint">
              Supported formats: PDF, DOC, DOCX, JPG, PNG (Max 10MB)
            </small>
          </div>

          <div className="upload__field">
            <label className="upload__label">Description (Optional)</label>
            <input
              type="text"
              className="upload__input"
              placeholder="e.g., Spring 2024 Schedule"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <button
            type="button"
            className="upload__button"
            disabled={!selectedFile || uploading}
            onClick={handleUpload}
          >
            {uploading ? 'Uploading...' : 'Upload Schedule'}
          </button>
        </div>

        {selectedFile && (
          <div className="upload__preview">
            <h3>Selected File:</h3>
            <p><strong>Name:</strong> {selectedFile.name}</p>
            <p><strong>Size:</strong> {formatFileSize(selectedFile.size)}</p>
            <p><strong>Type:</strong> {selectedFile.type}</p>
          </div>
        )}
      </div>

      {/* Schedules List */}
      <div className="schedule__list">
        <h2 className="schedule__sectionTitle">Your Schedules</h2>

        {loading ? (
          <div className="schedule__loading">Loading schedules...</div>
        ) : schedules.length === 0 ? (
          <div className="schedule__empty">
            <h3>No schedules uploaded yet</h3>
            <p>Upload your first study schedule to get started!</p>
          </div>
        ) : (
          <div className="schedules__grid">
            {schedules.map(schedule => (
              <div key={schedule.id} className="schedule__card">
                <div className="schedule__cardHeader">
                  <div className="schedule__icon">
                    {getFileIcon(schedule.fileType)}
                  </div>
                  <div className="schedule__actions">
                    <button
                      type="button"
                      className="schedule__delete"
                      onClick={() => handleDelete(schedule.id)}
                      title="Delete schedule"
                    >
                      🗑️
                    </button>
                  </div>
                </div>

                <div className="schedule__info">
                  <h3 className="schedule__name">{schedule.originalFileName}</h3>
                  {schedule.description && (
                    <p className="schedule__description">{schedule.description}</p>
                  )}
                  <div className="schedule__meta">
                    <span className="schedule__size">{formatFileSize(schedule.fileSize)}</span>
                    <span className="schedule__date">Uploaded {formatDate(schedule.uploadedAt)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
