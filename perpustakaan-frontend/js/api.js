const BASE_URL = 'http://localhost:8080/api';

const api = {
    // AUTH
    login: async (username, password) => {
        const res = await fetch(`${BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        return res;
    },

    register: async (data) => {
    const res = await fetch(`${BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            nama: data.nama,
            password: data.password,
            alamat: data.alamat,
            noHp: data.noHp,
            email: data.email  // ← pastikan ada ini!
        })
    });
    return res;
},

    // BUKU
    getBuku: async () => {
        const res = await fetch(`${BASE_URL}/buku`);
        return res.json();
    },

    tambahBuku: async (data) => {
    const res = await fetch(`${BASE_URL}/buku`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    });
    return res;
},

    updateBuku: async (id, data) => {
    const res = await fetch(`${BASE_URL}/buku/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    });
    return res;  // ← return res bukan res.json()
},


   deleteBuku: async (id) => {
    const res = await fetch(`${BASE_URL}/buku/${id}`, {
        method: 'DELETE'
    });
    return res;
},

    // ANGGOTA - sekarang pakai endpoint users
getAnggota: async () => {
    const res = await fetch(`${BASE_URL}/auth/anggota`);
    return res.json();
},

tambahAnggota: async (data) => {
    const res = await fetch(`${BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    });
    return res;
},

updateAnggota: async (id, data) => {
    const res = await fetch(`${BASE_URL}/auth/anggota/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    });
    return res;
},

deleteAnggota: async (id) => {
    const res = await fetch(`${BASE_URL}/auth/anggota/${id}`, {
        method: 'DELETE'
    });
    return res;
},

    // PEMINJAMAN
    getPeminjaman: async () => {
        const res = await fetch(`${BASE_URL}/peminjaman`);
        return res.json();
    },

    pinjamBuku: async (username, kodeBuku) => {
    const res = await fetch(`${BASE_URL}/peminjaman/pinjam`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, kodeBuku })
    });
    return res;
},

    kembalikanBuku: async (id) => {
        const res = await fetch(`${BASE_URL}/peminjaman/kembalikan/${id}`, {
            method: 'POST'
        });
        return res;  
    },

    getDenda: async () => {
    const res = await fetch(`${BASE_URL}/peminjaman/denda`);
    return res.json();
    },

    tandaiLunas: async (idPeminjaman) => {
    const res = await fetch(`${BASE_URL}/peminjaman/denda/lunas/${idPeminjaman}`, {
        method: 'POST'
    });
    return res;
    },

    forgotPassword: async (email) => {
    const res = await fetch(`${BASE_URL}/auth/forgot-password`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email })
    });
    return res;
},

resetPassword: async (token, newPassword, confirmPassword) => {
    const res = await fetch(`${BASE_URL}/auth/reset-password`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ token, newPassword, confirmPassword })
    });
    return res;
},

pinjamAnggota: async (username, kodeBuku) => {
    const res = await fetch(`${BASE_URL}/peminjaman/pinjam-anggota`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, kodeBuku })
    });
    return res;
},

kirimReminder: async () => {
    const res = await fetch(`${BASE_URL}/peminjaman/kirim-reminder`, {
        method: 'POST'
    });
    return res;
},

};