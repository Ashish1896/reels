document.addEventListener('DOMContentLoaded', () => {
    const downloadBtn = document.getElementById('download-btn');

    downloadBtn.addEventListener('click', () => {
        downloadBtn.style.transform = 'scale(0.98)';
        setTimeout(() => {
            downloadBtn.style.transform = 'none';
        }, 150);
    });
});
