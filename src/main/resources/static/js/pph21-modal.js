/**
 * 1. FUNGSI NAVIGASI HEADER
 */
window.handleGlobalHitung = function() {
    const modal = document.getElementById('pajakModal');
    
    if (modal) {
        // Jika kita di halaman Pegawai, langsung buka modal
        modal.showModal();
    } else {
        // Jika di halaman lain (Dashboard/Laporan), pindah ke Pegawai dengan parameter
        window.location.href = "/pegawai?showModal=true";
    }
};

/**
 * 2. AUTO-OPEN SAAT PINDAH HALAMAN
 */
document.addEventListener('DOMContentLoaded', () => {
    const urlParams = new URLSearchParams(window.location.search);
    const modal = document.getElementById('pajakModal');

    // Jika datang dari halaman lain lewat link header
    if (urlParams.get('showModal') === 'true' && modal) {
        modal.showModal();
        // Bersihkan URL agar tidak terbuka terus saat di-refresh
        window.history.replaceState({}, document.title, window.location.pathname);
    }

    // Menutup modal jika klik area luar
    if (modal) {
        modal.addEventListener('click', (e) => {
            const rect = modal.getBoundingClientRect();
            if (e.clientX < rect.left || e.clientX > rect.right || e.clientY < rect.top || e.clientY > rect.bottom) {
                modal.close();
            }
        });
    }
});

/**
 * 3. FUNGSI SUBMIT FORM DINAMIS
 */
window.prosesHitungPajak = function(formElement) {
    const idPegawai = document.getElementById('pegawaiSelect').value;
    if (idPegawai) {
        // Mengarahkan ke URL: /pph21/hitung/{id}
        formElement.action = "/pph21/hitung/" + idPegawai;
        return true; 
    }
    alert("Silakan pilih pegawai terlebih dahulu!");
    return false;
};

/**
 * 4. FUNGSI TUTUP
 */
window.tutupModal = function() {
    const modal = document.getElementById('pajakModal');
    if (modal) modal.close();
};