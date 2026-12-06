<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 — Halaman Tidak Ditemukan | Kostkus</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background: #F8F9FB;
            color: #111524;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }
        .card {
            background: #FFFFFF;
            border: 1px solid #E7E9EF;
            border-radius: 24px;
            max-width: 440px;
            width: 100%;
            padding: 40px 28px;
            text-align: center;
        }
        .icon-stage {
            position: relative;
            width: 84px;
            height: 84px;
            margin: 0 auto 18px;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .pulse-ring {
            position: absolute;
            width: 72px;
            height: 72px;
            border-radius: 999px;
            background: #FDECEC;
            animation: pulse 2.2s ease-in-out infinite;
        }
        .icon-core {
            position: relative;
            width: 56px;
            height: 56px;
            border-radius: 999px;
            background: #FFFFFF;
            border: 1px solid rgba(180, 35, 24, 0.25);
            display: flex;
            align-items: center;
            justify-content: center;
            color: #B42318;
            animation: bob 2.4s ease-in-out infinite;
        }
        .badge {
            display: inline-block;
            background: #FDECEC;
            color: #B42318;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.04em;
            padding: 5px 14px;
            border-radius: 999px;
            margin-bottom: 12px;
        }
        h1 { font-size: 20px; font-weight: 700; margin-bottom: 8px; }
        p { font-size: 14px; line-height: 1.55; color: #5C6478; margin-bottom: 24px; }
        .btn {
            display: inline-block;
            background: #111524;
            color: #FFFFFF;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            padding: 12px 24px;
            border-radius: 999px;
            transition: transform 0.15s ease, background 0.15s ease;
        }
        .btn:hover { background: #1D2540; transform: translateY(-1px); }
        @keyframes pulse {
            0%, 100% { transform: scale(1); opacity: 0.9; }
            50% { transform: scale(1.18); opacity: 0.5; }
        }
        @keyframes bob {
            0%, 100% { transform: translateY(0) rotate(-4deg); }
            50% { transform: translateY(-5px) rotate(4deg); }
        }
    </style>
</head>
<body>
    <div class="card">
        <div class="icon-stage">
            <div class="pulse-ring"></div>
            <div class="icon-core">
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="11" cy="11" r="8"></circle>
                    <path d="m21 21-4.3-4.3"></path>
                    <path d="M8 8l6 6"></path>
                </svg>
            </div>
        </div>
        <span class="badge">STATUS 404</span>
        <h1>Halaman Tidak Ditemukan</h1>
        <p>Alamat yang Anda buka tidak tersedia atau sudah dipindahkan. Kembali ke beranda Kostkus untuk melanjutkan.</p>
        <a href="{{ url('/') }}" class="btn">Kembali ke Beranda</a>
    </div>
</body>
</html>
