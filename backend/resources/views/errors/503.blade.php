<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>503 — Layanan Dalam Pemeliharaan | Kostkus</title>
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
            background: #FEF3C7;
            animation: pulse 2s ease-in-out infinite;
        }
        .icon-core {
            position: relative;
            width: 56px;
            height: 56px;
            border-radius: 999px;
            background: #FFFFFF;
            border: 1px solid rgba(180, 83, 9, 0.25);
            display: flex;
            align-items: center;
            justify-content: center;
            color: #B45309;
            animation: floatY 2.2s ease-in-out infinite;
        }
        .badge {
            display: inline-block;
            background: #FEF3C7;
            color: #B45309;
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
        }
        @keyframes pulse {
            0%, 100% { transform: scale(1); opacity: 0.9; }
            50% { transform: scale(1.18); opacity: 0.45; }
        }
        @keyframes floatY {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-5px); }
        }
    </style>
</head>
<body>
    <div class="card">
        <div class="icon-stage">
            <div class="pulse-ring"></div>
            <div class="icon-core">
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M5 22h14"></path>
                    <path d="M5 2h14"></path>
                    <path d="M17 22v-4.172a2 2 0 0 0-.586-1.414L12 12l-4.414 4.414A2 2 0 0 0 7 17.828V22"></path>
                    <path d="M7 2v4.172a2 2 0 0 0 .586 1.414L12 12l4.414-4.414A2 2 0 0 0 17 6.172V2"></path>
                </svg>
            </div>
        </div>
        <span class="badge">STATUS 503</span>
        <h1>Layanan Sedang Pemeliharaan</h1>
        <p>Server Kostkus sedang dalam pembaruan singkat. Silakan coba kembali dalam beberapa saat.</p>
        <a href="{{ url('/') }}" class="btn">Coba Lagi</a>
    </div>
</body>
</html>
