// Cek login
const user = JSON.parse(localStorage.getItem('user'));
if (!user || user.role !== 'admin') {
    window.location.href = 'index.html';
}

document.getElementById('userInfo').textContent = user.username;
document.getElementById('welcomeName').textContent = user.username;

let allBuku = [];
let allAnggota = [];
let allPeminjaman = [];

// Load semua data
async function loadAll() {
    allBuku = await api.getBuku();
    allAnggota = await api.getAnggota();
    allPeminjaman = await api.getPeminjaman();

    const dipinjam = allPeminjaman.filter(p => p.status === 'dipinjam');
    const terlambat = dipinjam.filter(p => new Date(p.tglKembali) < new Date());

    document.getElementById('totalBuku').textContent = allBuku.length;
    document.getElementById('totalAnggota').textContent = allAnggota.length;
    document.getElementById('totalDipinjam').textContent = dipinjam.length;
    document.getElementById('totalTerlambat').textContent = terlambat.length;

    renderBuku(allBuku);
    renderAnggota(allAnggota);
    renderPeminjaman(allPeminjaman);
    loadRecentPeminjaman(); // ← tambah ini
    loadTopAnggota();       // ← tambah ini
}

// Show section
function showSection(name) {
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    document.getElementById('section-' + name).classList.add('active');
    document.querySelectorAll('.sidebar-menu a').forEach(a => a.classList.remove('active'));
    event.target.closest('a').classList.add('active');
    
    if (name === 'denda') {
        loadDenda();
    } else if (name === 'laporan') {
        loadAll().then(() => loadLaporan());
    } else {
        loadAll();
    }
}

// ===== BUKU =====
function renderBuku(list) {
    const tbody = document.getElementById('tableBuku');
    tbody.innerHTML = list.map(b => `
        <tr>
            <td>${b.kodeBuku}</td>
            <td>${b.judul}</td>
            <td>${b.pengarang}</td>
            <td><span class="badge ${b.stok > 0 ? 'badge-success' : 'badge-danger'}">${b.stok}</span></td>
            <td>
                <button class="btn btn-primary" onclick="editBuku(${b.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-danger" onclick="deleteBuku(${b.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

function filterBuku(keyword) {
    const filtered = allBuku.filter(b => 
        b.judul.toLowerCase().includes(keyword.toLowerCase()) ||
        b.kodeBuku.toLowerCase().includes(keyword.toLowerCase()) ||
        b.pengarang.toLowerCase().includes(keyword.toLowerCase())
    );
    renderBuku(filtered);
}

async function saveBuku() {
    const id = document.getElementById('bukuId').value;
    const data = {
        kodeBuku: document.getElementById('kodeBuku').value,
        judul: document.getElementById('judulBuku').value,
        pengarang: document.getElementById('pengarangBuku').value,
        stok: parseInt(document.getElementById('stokBuku').value)
    };

    if (!data.kodeBuku || !data.judul || !data.pengarang) {
        alert('Kode buku, judul, dan pengarang tidak boleh kosong!');
        return;
    }

    if (id) {
        const res = await api.updateBuku(id, data);
        if (res.ok) {
            alert('Buku berhasil diupdate!');
        } else {
            const msg = await res.text();
            alert(msg);
            return;
        }
    } else {
        const res = await api.tambahBuku(data);
        if (res.ok) {
            alert('Buku berhasil ditambahkan!');
        } else {
            const msg = await res.text();
            alert(msg);
            return;
        }
    }

    clearFormBuku();
    loadAll();
}

function editBuku(id) {
    const buku = allBuku.find(b => b.id === id);
    document.getElementById('bukuId').value = buku.id;
    document.getElementById('kodeBuku').value = buku.kodeBuku;
    document.getElementById('judulBuku').value = buku.judul;
    document.getElementById('pengarangBuku').value = buku.pengarang;
    document.getElementById('stokBuku').value = buku.stok;
    document.getElementById('formBukuTitle').textContent = '✏️ Edit Buku';
}

async function deleteBuku(id) {
    if (!confirm('Yakin ingin menghapus buku ini?')) return;
    const res = await api.deleteBuku(id);
    if (res.ok) {
        alert('Buku berhasil dihapus!');
        await loadAll(); // ← reload data setelah hapus
    } else {
        const msg = await res.text();
        alert(msg);
    }
}

function clearFormBuku() {
    document.getElementById('bukuId').value = '';
    document.getElementById('kodeBuku').value = '';
    document.getElementById('judulBuku').value = '';
    document.getElementById('pengarangBuku').value = '';
    document.getElementById('stokBuku').value = '';
    document.getElementById('formBukuTitle').textContent = '➕ Tambah Buku';
}

function renderAnggota(list) {
    const tbody = document.getElementById('tableAnggota');
    tbody.innerHTML = list.map(a => `
        <tr>
            <td>${a.username}</td>
            <td>${a.email || '-'}</td>
            <td>${a.alamat || '-'}</td>
            <td>${a.noHp || '-'}</td>
            <td>
                <button class="btn btn-primary" onclick="editAnggota(${a.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-danger" onclick="deleteAnggota(${a.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

function filterAnggota(keyword) {
    const filtered = allAnggota.filter(a => 
        (a.username && a.username.toLowerCase().includes(keyword.toLowerCase())) ||
        (a.noHp && a.noHp.includes(keyword)) ||
        (a.alamat && a.alamat.toLowerCase().includes(keyword.toLowerCase())) ||
        (a.email && a.email.toLowerCase().includes(keyword.toLowerCase()))
    );
    renderAnggota(filtered);
}

async function saveAnggota() {
    const id = document.getElementById('anggotaId').value;
    const data = {
        nama: document.getElementById('namaAnggota').value,
        alamat: document.getElementById('alamatAnggota').value,
        noHp: document.getElementById('noHpAnggota').value,
        email: document.getElementById('emailAnggota').value
    };

    if (!data.nama) {
        alert('Nama tidak boleh kosong!');
        return;
    }

    // Kalau tidak ada id yang dipilih → tidak bisa tambah
    if (!id) {
        alert('Tidak bisa daftar akun disini! Gunakan halaman Register.');
        clearFormAnggota();
        return;
    }

    // Update saja
    const res = await api.updateAnggota(id, data);
    if (res.ok) {
        alert('Anggota berhasil diupdate!');
    } else {
        const msg = await res.text();
        alert(msg);
        return;
    }

    clearFormAnggota();
    loadAll();
}

function editAnggota(id) {
    const a = allAnggota.find(a => a.id === id);
    if (!a) return;
    
    document.getElementById('anggotaId').value = a.id;
    document.getElementById('namaAnggota').value = a.username; // ← pakai username
    document.getElementById('alamatAnggota').value = a.alamat || '';
    document.getElementById('noHpAnggota').value = a.noHp || '';
    document.getElementById('emailAnggota').value = a.email || '';
    
    document.querySelector('.form-container').scrollIntoView({ behavior: 'smooth' });
}

async function deleteAnggota(id) {
    if (!confirm('Yakin ingin menghapus anggota ini?')) return;
    
    try {
        const res = await api.deleteAnggota(id);
        if (res.ok) {
            alert('Anggota berhasil dihapus!');
            await loadAll();
        } else {
            const msg = await res.text();
            alert('Gagal menghapus: ' + msg);
        }
    } catch (err) {
        alert('Error: ' + err.message);
    }
}

function clearFormAnggota() {
    document.getElementById('anggotaId').value = '';
    document.getElementById('namaAnggota').value = '';
    document.getElementById('alamatAnggota').value = '';
    document.getElementById('noHpAnggota').value = '';
    document.getElementById('emailAnggota').value = ''; // ← tambah ini
}

function renderPeminjaman(list) {
    const tbody = document.getElementById('tablePeminjaman');
    tbody.innerHTML = list.map(p => `
        <tr>
            <td>${p.usernameAnggota || '(Anggota dihapus)'}</td>
            <td>${p.buku ? p.buku.judul : '-'}</td>
            <td>${p.tglPinjam}</td>
            <td>${p.tglKembali}</td>
            <td><span class="badge ${p.status === 'dipinjam' ? 'badge-warning' : 'badge-success'}">
                ${p.status}
            </span></td>
            <td>
                ${p.status === 'dipinjam' ? 
                    `<button class="btn btn-success" onclick="kembalikanBuku(${p.id})">
                        <i class="fas fa-undo"></i> Kembalikan
                    </button>` : 
                    '<span class="badge badge-success">✅ Dikembalikan</span>'}
            </td>
        </tr>
    `).join('');
}

async function pinjamBuku() {
    const username = document.getElementById('nimPinjam').value;
    const kodeBuku = document.getElementById('kodePinjam').value;

    if (!username || !kodeBuku) {
        alert('Username dan kode buku tidak boleh kosong!');
        return;
    }

    const res = await api.pinjamBuku(username, kodeBuku);
    const msg = await res.text();

    if (res.ok) {
        alert('Peminjaman berhasil!');
        document.getElementById('nimPinjam').value = '';
        document.getElementById('kodePinjam').value = '';
        loadAll();
    } else {
        alert(msg);
    }
}

async function kembalikanBuku(id) {
    if (!confirm('Kembalikan buku ini?')) return;
    const res = await api.kembalikanBuku(id);
    const msg = await res.text();
    alert(msg);
    loadAll();
}

async function kirimReminder() {
    if (!confirm('Kirim reminder ke semua anggota yang deadline besok?')) return;
    
    const res = await api.kirimReminder();
    const msg = await res.text();
    alert(msg);
}

// Logout
function logout() {
    if (confirm('Yakin ingin logout?')) {
        localStorage.removeItem('user');
        window.location.href = 'index.html';
    }
}

// ===== DENDA =====
async function loadDenda() {
    const list = await api.getDenda();
    const tbody = document.getElementById('tableDenda');
    
    if (list.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; color:rgba(255,255,255,0.3)">
            Tidak ada denda</td></tr>`;
        return;
    }
    
    tbody.innerHTML = list.map(d => `
        <tr>
            <td>${d.namaAnggota}</td>
            <td>${d.judulBuku}</td>
            <td>${d.tglKembali}</td>
            <td>${d.tglKembaliAktual}</td>
            <td><span class="badge badge-danger">Rp ${d.jumlahDenda.toLocaleString()}</span></td>
            <td>
                ${d.statusBayar === 'sudah' ? 
                    '<span class="badge badge-success">✅ Lunas</span>' : 
                    `<button class="btn btn-success" onclick="tandaiLunas(${d.id})">
                        <i class="fas fa-check"></i> Tandai Lunas
                    </button>`
                }
            </td>
        </tr>
    `).join('');
}

async function tandaiLunas(id) {
    if (!confirm('Tandai denda ini sebagai lunas?')) return;
    const res = await api.tandaiLunas(id);
    if (res.ok) {
        alert('Denda berhasil ditandai lunas!');
        loadDenda();
    }
}

// Tanggal hari ini
const hari = ['Minggu','Senin','Selasa','Rabu','Kamis','Jumat','Sabtu'];
const bulan = ['Januari','Februari','Maret','April','Mei','Juni','Juli',
               'Agustus','September','Oktober','November','Desember'];
const now = new Date();
const tanggal = `${hari[now.getDay()]}, ${now.getDate()} ${bulan[now.getMonth()]} ${now.getFullYear()}`;
document.getElementById('tanggalHari').textContent = tanggal;

// Recent Peminjaman
function loadRecentPeminjaman() {
    const recent = [...allPeminjaman]
        .slice(-5)
        .reverse();

    const container = document.getElementById('recentPeminjaman');
    if (!container) return;

    if (recent.length === 0) {
        container.innerHTML = `<p style="color:rgba(255,255,255,0.3); text-align:center; padding:20px;">
            Belum ada peminjaman</p>`;
        return;
    }

    container.innerHTML = recent.map(p => `
    <div class="recent-item">
        <div class="recent-avatar">
            ${p.usernameAnggota ? p.usernameAnggota.charAt(0).toUpperCase() : '?'}
        </div>
        <div class="recent-info">
            <p>${p.usernameAnggota || '-'} → ${p.buku ? p.buku.judul : '-'}</p>
            <span>${p.tglPinjam} • 
                <span style="color: ${p.status === 'dipinjam' ? '#e2b96f' : '#2ecc71'}">
                    ${p.status}
                </span>
            </span>
        </div>
    </div>
`).join('');
}

// Top Anggota Teraktif
function loadTopAnggota() {
    const anggotaCount = {};
    allPeminjaman.forEach(p => {
        if (p.usernameAnggota) {
            anggotaCount[p.usernameAnggota] = (anggotaCount[p.usernameAnggota] || 0) + 1;
        }
    });
    // sisa code sama


    const sorted = Object.entries(anggotaCount)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 5);

    const container = document.getElementById('topAnggota');
    if (!container) return;

    if (sorted.length === 0) {
        container.innerHTML = `<p style="color:rgba(255,255,255,0.3); text-align:center; padding:20px;">
            Belum ada data</p>`;
        return;
    }

    container.innerHTML = sorted.map(([nama, count], index) => `
        <div class="top-anggota-item">
            <div class="top-rank ${index === 0 ? 'rank-1' : index === 1 ? 'rank-2' : index === 2 ? 'rank-3' : 'rank-other'}">
                ${index + 1}
            </div>
            <div class="top-anggota-info">
                <p>${nama}</p>
                <span>${count}x meminjam</span>
            </div>
        </div>
    `).join('');
}

// ===== LAPORAN =====
let chartPeminjaman = null;
let chartStatus = null;
let chartBukuPopuler = null;

function loadLaporan() {
    // Update statistik
    document.getElementById('laporanBuku').textContent = allBuku.length;
    document.getElementById('laporanAnggota').textContent = allAnggota.length;
    document.getElementById('laporanDipinjam').textContent = allPeminjaman.filter(p => p.status === 'dipinjam').length;
    document.getElementById('laporanDikembalikan').textContent = allPeminjaman.filter(p => p.status === 'dikembalikan').length;

    loadChartPeminjaman();
    loadChartStatus();
    loadChartBukuPopuler();
    loadTabelDenda();
}

function loadChartPeminjaman() {
    const bulanLabel = ['Jan','Feb','Mar','Apr','Mei','Jun','Jul','Ags','Sep','Okt','Nov','Des'];
    const data = new Array(12).fill(0);

    allPeminjaman.forEach(p => {
        if (p.tglPinjam) {
            const bulan = new Date(p.tglPinjam).getMonth();
            data[bulan]++;
        }
    });

    if (chartPeminjaman) chartPeminjaman.destroy();
    
    const ctx = document.getElementById('chartPeminjaman').getContext('2d');
    chartPeminjaman = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: bulanLabel,
            datasets: [{
                label: 'Jumlah Peminjaman',
                data: data,
                backgroundColor: 'rgba(226,185,111,0.7)',
                borderColor: '#e2b96f',
                borderWidth: 1,
                borderRadius: 5
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { labels: { color: 'rgba(255,255,255,0.7)' } }
            },
            scales: {
                x: { ticks: { color: 'rgba(255,255,255,0.7)' }, grid: { color: 'rgba(255,255,255,0.05)' } },
                y: { ticks: { color: 'rgba(255,255,255,0.7)' }, grid: { color: 'rgba(255,255,255,0.05)' }, beginAtZero: true }
            }
        }
    });
}

function loadChartStatus() {
    const dipinjam = allPeminjaman.filter(p => p.status === 'dipinjam').length;
    const dikembalikan = allPeminjaman.filter(p => p.status === 'dikembalikan').length;

    if (chartStatus) chartStatus.destroy();

    const ctx = document.getElementById('chartStatus').getContext('2d');
    chartStatus = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Dipinjam', 'Dikembalikan'],
            datasets: [{
                data: [dipinjam, dikembalikan],
                backgroundColor: ['rgba(226,185,111,0.8)', 'rgba(46,204,113,0.8)'],
                borderColor: ['#e2b96f', '#2ecc71'],
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { 
                    labels: { color: 'rgba(255,255,255,0.7)' },
                    position: 'bottom'
                }
            }
        }
    });
}

function loadChartBukuPopuler() {
    const bukuCount = {};
    allPeminjaman.forEach(p => {
        if (p.buku) {
            const judul = p.buku.judul.length > 15 ? p.buku.judul.substring(0, 15) + '...' : p.buku.judul;
            bukuCount[judul] = (bukuCount[judul] || 0) + 1;
        }
    });

    const sorted = Object.entries(bukuCount).sort((a, b) => b[1] - a[1]).slice(0, 5);
    const labels = sorted.map(([judul]) => judul);
    const data = sorted.map(([, count]) => count);

    if (chartBukuPopuler) chartBukuPopuler.destroy();

    const ctx = document.getElementById('chartBukuPopuler').getContext('2d');
    chartBukuPopuler = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Jumlah Dipinjam',
                data: data,
                backgroundColor: 'rgba(52,152,219,0.7)',
                borderColor: '#3498db',
                borderWidth: 1,
                borderRadius: 5
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            plugins: {
                legend: { labels: { color: 'rgba(255,255,255,0.7)' } }
            },
            scales: {
                x: { ticks: { color: 'rgba(255,255,255,0.7)' }, grid: { color: 'rgba(255,255,255,0.05)' }, beginAtZero: true },
                y: { ticks: { color: 'rgba(255,255,255,0.7)' }, grid: { color: 'rgba(255,255,255,0.05)' } }
            }
        }
    });
}

async function loadTabelDenda() {
    const dendaList = await api.getDenda();
    const tbody = document.getElementById('tabelRingkasanDenda');
    if (!tbody) return;

    // Grouping denda per anggota
    const dendaPerAnggota = {};
    dendaList.forEach(d => {
        if (!dendaPerAnggota[d.namaAnggota]) {
            dendaPerAnggota[d.namaAnggota] = { total: 0, lunas: 0, belum: 0 };
        }
        dendaPerAnggota[d.namaAnggota].total += d.jumlahDenda;
        if (d.statusBayar === 'sudah') {
            dendaPerAnggota[d.namaAnggota].lunas += d.jumlahDenda;
        } else {
            dendaPerAnggota[d.namaAnggota].belum += d.jumlahDenda;
        }
    });

    if (Object.keys(dendaPerAnggota).length === 0) {
        tbody.innerHTML = `<tr><td colspan="3" style="text-align:center; color:rgba(255,255,255,0.3)">
            Tidak ada denda</td></tr>`;
        return;
    }

    tbody.innerHTML = Object.entries(dendaPerAnggota).map(([nama, data]) => `
        <tr>
            <td>${nama}</td>
            <td><span class="badge badge-danger">Rp ${data.total.toLocaleString()}</span></td>
            <td>
                ${data.belum > 0 ? 
                    `<span class="badge badge-danger">❌ Belum Lunas (Rp ${data.belum.toLocaleString()})</span>` :
                    `<span class="badge badge-success">✅ Lunas</span>`
                }
            </td>
        </tr>
    `).join('');
}

function exportLaporanPDF() {
    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();

    // Header
    doc.setFontSize(18);
    doc.setTextColor(40);
    doc.text('Laporan Statistik Perpustakaan Kampus', 14, 20);
    
    doc.setFontSize(10);
    doc.setTextColor(100);
    doc.text(`Tanggal: ${new Date().toLocaleDateString('id-ID')}`, 14, 28);

    // Statistik Summary
    doc.setFontSize(12);
    doc.setTextColor(0);
    doc.text('Ringkasan Statistik:', 14, 40);
    
    doc.setFontSize(10);
    doc.text(`Total Buku: ${allBuku.length}`, 14, 48);
    doc.text(`Total Anggota: ${allAnggota.length}`, 14, 54);
    doc.text(`Sedang Dipinjam: ${allPeminjaman.filter(p => p.status === 'dipinjam').length}`, 14, 60);
    doc.text(`Dikembalikan: ${allPeminjaman.filter(p => p.status === 'dikembalikan').length}`, 14, 66);

    // Tabel Peminjaman
    const tableData = allPeminjaman.map(p => [
        p.usernameAnggota || '-',
        p.buku ? p.buku.judul : '-',
        p.tglPinjam,
        p.tglKembali,
        p.status
    ]);

    doc.autoTable({
        startY: 75,
        head: [['Anggota', 'Buku', 'Tgl Pinjam', 'Tgl Kembali', 'Status']],
        body: tableData,
        theme: 'grid',
        headStyles: { fillColor: [226, 185, 111] },
        styles: { fontSize: 8 }
    });

    // Tabel Denda
    const finalY = (doc.lastAutoTable && doc.lastAutoTable.finalY) ? doc.lastAutoTable.finalY + 10 : 75;
    doc.setFontSize(12);
    doc.text('Ringkasan Denda:', 14, finalY);

    api.getDenda().then(dendaList => {
        const dendaData = dendaList.map(d => [
            d.namaAnggota,
            d.judulBuku,
            'Rp ' + d.jumlahDenda.toLocaleString(),
            d.statusBayar === 'sudah' ? 'Lunas' : 'Belum Lunas'
        ]);

        doc.autoTable({
            startY: finalY + 5,
            head: [['Anggota', 'Buku', 'Denda', 'Status']],
            body: dendaData,
            theme: 'grid',
            headStyles: { fillColor: [231, 76, 60] },
            styles: { fontSize: 8 }
        });

        // Save PDF
        doc.save(`Laporan_Perpustakaan_${new Date().toISOString().slice(0,10)}.pdf`);
    });
}
// Load data saat halaman dibuka
loadAll();