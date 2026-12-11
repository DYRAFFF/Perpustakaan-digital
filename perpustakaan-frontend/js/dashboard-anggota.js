const user = JSON.parse(localStorage.getItem('user'));
if (!user || user.role !== 'anggota') {
    window.location.href = 'index.html';
}

document.getElementById('userInfo').textContent = user.username;
document.getElementById('welcomeName').textContent = user.username;

let allPeminjaman = [];

async function loadAll() {
    const semua = await api.getPeminjaman();
    // Filter pakai usernameAnggota bukan anggota.nama
    allPeminjaman = semua.filter(p => 
        p.usernameAnggota === user.username
    );

    const dipinjam = allPeminjaman.filter(p => p.status === 'dipinjam');
    const terlambat = dipinjam.filter(p => new Date(p.tglKembali) < new Date());

    document.getElementById('totalDipinjam').textContent = dipinjam.length;
    document.getElementById('totalTerlambat').textContent = terlambat.length;
    document.getElementById('totalRiwayat').textContent = allPeminjaman.length;

    renderRiwayat(allPeminjaman);
}

function showSection(name) {
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    document.getElementById('section-' + name).classList.add('active');
    document.querySelectorAll('.sidebar-menu a').forEach(a => a.classList.remove('active'));
    event.target.closest('a').classList.add('active');
    
    if (name === 'denda') {
        loadDenda();
    } else if (name === 'pinjam') {
        loadAll();
        loadBukuAnggota();
    } else {
        loadAll();
    }
}

function renderRiwayat(list) {
    const tbody = document.getElementById('tableRiwayat');
    tbody.innerHTML = list.map(p => {
        const terlambat = p.status === 'dipinjam' && new Date(p.tglKembali) < new Date();
        return `
        <tr>
            <td>${p.buku ? p.buku.judul : '-'}</td>
            <td>${p.tglPinjam}</td>
            <td>${p.tglKembali}</td>
            <td>${p.tglKembaliAktual || '-'}</td>
            <td><span class="badge ${p.status === 'dipinjam' ? 
                (terlambat ? 'badge-danger' : 'badge-warning') : 
                'badge-success'}">
                ${terlambat ? '⚠️ Terlambat' : p.status}
            </span></td>
        </tr>
    `}).join('');
}

function logout() {
    if (confirm('Yakin ingin logout?')) {
        localStorage.removeItem('user');
        window.location.href = 'index.html';
    }
}

// ===== DENDA =====
let dendaIdBayar = null;
let dendaJumlahBayar = 0;

async function loadDenda() {
    const semua = await api.getDenda();
    
    // Filter denda milik anggota yang login
    const dendaAnggota = semua.filter(d => 
        d.namaAnggota === user.username
    );

    const tbody = document.getElementById('tableDendaAnggota');
    if (!tbody) return;

    if (dendaAnggota.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; 
            color:rgba(255,255,255,0.3); padding:20px;">
            Tidak ada denda! 🎉</td></tr>`;
        return;
    }

    tbody.innerHTML = dendaAnggota.map(d => `
        <tr>
            <td>${d.judulBuku}</td>
            <td>${d.tglKembali}</td>
            <td>${d.tglKembaliAktual || '-'}</td>
            <td><span class="badge badge-danger">Rp ${d.jumlahDenda.toLocaleString()}</span></td>
            <td>
                ${d.statusBayar === 'sudah' ? 
                    '<span class="badge badge-success">✅ Lunas</span>' : 
                    '<span class="badge badge-danger">❌ Belum Lunas</span>'
                }
            </td>
            <td>
                ${d.statusBayar !== 'sudah' ? 
                    `<button class="btn btn-primary" onclick="bukaBayar(${d.id}, ${d.jumlahDenda})">
                        <i class="fas fa-credit-card"></i> Bayar
                    </button>` : '-'
                }
            </td>
        </tr>
    `).join('');
}

function bukaBayar(id, jumlah) {
    dendaIdBayar = id;
    dendaJumlahBayar = jumlah;
    document.getElementById('totalDendaBayar').textContent = 'Rp ' + jumlah.toLocaleString();
    document.getElementById('modalBayar').classList.add('active');
}

function tutupModalBayar() {
    document.getElementById('modalBayar').classList.remove('active');
    dendaIdBayar = null;
    dendaJumlahBayar = 0;
}

function pilihMetode(metode) {
    document.getElementById('modalBayar').classList.remove('active');
    
    if (metode === 'qris') {
        document.getElementById('qrisTotalDenda').textContent = 'Rp ' + dendaJumlahBayar.toLocaleString();
        document.getElementById('modalQris').classList.add('active');
    } else {
        document.getElementById('cashTotalDenda').textContent = 'Rp ' + dendaJumlahBayar.toLocaleString();
        document.getElementById('modalCash').classList.add('active');
    }
}

function kembaliPilihMetode() {
    document.getElementById('modalQris').classList.remove('active');
    document.getElementById('totalDendaBayar').textContent = 'Rp ' + dendaJumlahBayar.toLocaleString();
    document.getElementById('modalBayar').classList.add('active');
}

function tutupModalCash() {
    document.getElementById('modalCash').classList.remove('active');
}

async function konfirmasiQris() {
    const res = await api.tandaiLunas(dendaIdBayar);
    
    if (res.ok) {
        document.getElementById('modalQris').classList.remove('active');
        alert('✅ Pembayaran QRIS berhasil! Denda sudah lunas!');
        loadDenda();
    } else {
        alert('Gagal memproses pembayaran!');
    }
}

async function pinjamBukuAnggota() {
    const kodeBuku = document.getElementById('kodeBukuPinjam').value;
    
    if (!kodeBuku) {
        alert('Kode buku tidak boleh kosong!');
        return;
    }

    const res = await api.pinjamAnggota(user.username, kodeBuku);
    
    if (res.ok) {
        const bukti = await res.json();
        
        document.getElementById('buktiNamaBuku').textContent = bukti.namaBuku || '-';
        document.getElementById('buktiPengarang').textContent = bukti.pengarang || '-';
        document.getElementById('buktiNamaAnggota').textContent = bukti.namaAnggota || '-';
        document.getElementById('buktiTglPinjam').textContent = bukti.tglPinjam || '-';
        document.getElementById('buktiTglKembali').textContent = bukti.tglKembali || '-';
        document.getElementById('buktiStatus').textContent = bukti.status || '-';
        
        // Buka modal
        document.getElementById('modalBukti').classList.add('active');
        document.getElementById('kodeBukuPinjam').value = '';
    } else {
        const msg = await res.text();
        alert(msg);
    }
}

function tutupModalBukti() {
    document.getElementById('modalBukti').classList.remove('active');
    loadAll();
}

let allBukuAnggota = [];

async function loadBukuAnggota() {
    allBukuAnggota = await api.getBuku();
    renderBukuAnggota(allBukuAnggota);
}

function renderBukuAnggota(list) {
    const tbody = document.getElementById('tableBukuAnggota');
    if (!tbody) return;

    tbody.innerHTML = list.map(b => `
        <tr>
            <td>${b.kodeBuku}</td>
            <td>${b.judul}</td>
            <td>${b.pengarang}</td>
            <td>
                <span class="badge ${b.stok > 0 ? 'badge-success' : 'badge-danger'}">
                    ${b.stok > 0 ? b.stok + ' tersedia' : 'Habis'}
                </span>
            </td>
            <td>
                ${b.stok > 0 ? 
                    `<button class="btn btn-primary" onclick="pilihBuku('${b.kodeBuku}')">
                        <i class="fas fa-hand-holding-heart"></i> Pilih
                    </button>` : 
                    '<span style="color:rgba(255,255,255,0.3); font-size:12px;">Tidak tersedia</span>'
                }
            </td>
        </tr>
    `).join('');
}

function filterBukuAnggota(keyword) {
    const filtered = allBukuAnggota.filter(b =>
        b.judul.toLowerCase().includes(keyword.toLowerCase()) ||
        b.kodeBuku.toLowerCase().includes(keyword.toLowerCase()) ||
        b.pengarang.toLowerCase().includes(keyword.toLowerCase())
    );
    renderBukuAnggota(filtered);
}

function pilihBuku(kodeBuku) {
    document.getElementById('kodeBukuPinjam').value = kodeBuku;
    // Scroll ke form
    document.querySelector('.form-container').scrollIntoView({ behavior: 'smooth' });
}

function downloadStruk() {
    const struk = document.getElementById('strukContent');
    
    html2canvas(struk, {
        backgroundColor: '#16213e',
        scale: 2
    }).then(canvas => {
        const link = document.createElement('a');
        link.download = `Bukti_Peminjaman_${new Date().getTime()}.png`;
        link.href = canvas.toDataURL('image/png');
        link.click();
    });
}

// Auto refresh denda setiap 5 detik
setInterval(() => {
    const sectionDenda = document.getElementById('section-denda');
    if (sectionDenda && sectionDenda.classList.contains('active')) {
        loadDenda();
    }
}, 3000);

loadAll();