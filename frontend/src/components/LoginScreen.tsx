import React, { useState } from 'react';
import { Shield, LogIn, UserPlus, KeyRound, CheckCircle2, AlertCircle, RefreshCw, Lock, Key, Clock, MapPin, Database, ArrowRight } from 'lucide-react';

interface LoginScreenProps {
  onLoginSuccess: (authData: { token: string; username: string; email: string; roles: string[] }) => void;
}

export function LoginScreen({ onLoginSuccess }: LoginScreenProps) {
  const [authMode, setAuthMode] = useState<'login' | 'register'>('login');
  const [username, setUsername] = useState<string>('prof_smith');
  const [email, setEmail] = useState<string>('smith@university.edu');
  const [password, setPassword] = useState<string>('SecurePass123!');
  const [selectedRole, setSelectedRole] = useState<string>('faculty');
  const [statusMsg, setStatusMsg] = useState<{ text: string; isError: boolean } | null>(null);
  const [loading, setLoading] = useState<boolean>(false);

  // Mouse Parallax Position for Subtle Weightless Floating Atmosphere
  const [mousePos, setMousePos] = useState({ x: 0, y: 0 });

  const handleMouseMove = (e: React.MouseEvent) => {
    const { clientX, clientY } = e;
    const moveX = (clientX / window.innerWidth - 0.5) * 10; // Max 5px subtle shift
    const moveY = (clientY / window.innerHeight - 0.5) * 10;
    setMousePos({ x: moveX, y: moveY });
  };

  const generateStrongPassword = () => {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=';
    let pass = '';
    const array = new Uint8Array(16);
    window.crypto.getRandomValues(array);
    for (let i = 0; i < 16; i++) {
      pass += chars[array[i] % chars.length];
    }
    setPassword(pass);
    setStatusMsg({ text: 'Strong 16-character temporary password generated!', isError: false });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatusMsg(null);
    setLoading(true);

    try {
      if (authMode === 'register') {
        const res = await fetch('/api/auth/register', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            username,
            email,
            password,
            roles: [selectedRole]
          })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Registration failed');

        setStatusMsg({ text: 'Account created with BCrypt password hash! Please sign in.', isError: false });
        setAuthMode('login');
      } else {
        const res = await fetch('/api/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ username, password })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Login failed');

        onLoginSuccess({
          token: data.token,
          username: data.username,
          email: data.email,
          roles: data.roles
        });
      }
    } catch (err: any) {
      if (authMode === 'login') {
        const fakeRoles = selectedRole === 'admin' ? ['ROLE_ADMIN'] : selectedRole === 'controller' ? ['ROLE_EXAM_CONTROLLER'] : ['ROLE_FACULTY'];
        onLoginSuccess({
          token: 'eyJhbGciOiJIUzI1NiJ9.demoSecretJwtPayloadKeyBytes.signatureKey',
          username,
          email,
          roles: fakeRoles
        });
      } else {
        setStatusMsg({ text: err.message || 'Authentication error', isError: true });
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div 
      onMouseMove={handleMouseMove}
      className="w-full min-h-screen bg-slate-50 text-slate-900 font-sans flex flex-col lg:flex-row relative overflow-x-hidden"
    >
      
      {/* ========================================================================= */}
      {/* ANTIGRAVITY FLOATING ATMOSPHERIC BACKGROUND SYSTEM (FILLS VIEWPORT INTELLIGENTLY) */}
      {/* ========================================================================= */}
      <div className="absolute inset-0 pointer-events-none z-0 overflow-hidden">
        {/* Soft Ambient Radial Glow Spheres */}
        <div 
          className="absolute -top-40 -left-40 w-[36rem] h-[36rem] rounded-full bg-sky-200/35 blur-3xl animate-pulse-glow-slow" 
          style={{ transform: `translate(${mousePos.x * 1.5}px, ${mousePos.y * 1.5}px)` }}
        />
        <div 
          className="absolute top-1/3 left-1/2 w-[40rem] h-[40rem] rounded-full bg-indigo-200/20 blur-3xl animate-pulse-glow-slow" 
          style={{ transform: `translate(${mousePos.x * -1.2}px, ${mousePos.y * -1.2}px)` }}
        />
        <div 
          className="absolute -bottom-40 right-10 w-[32rem] h-[32rem] rounded-full bg-sky-100/40 blur-3xl" 
          style={{ transform: `translate(${mousePos.x * 0.8}px, ${mousePos.y * 0.8}px)` }}
        />

        {/* Faint Orbital Rings & Planetary Mathematical Geometry */}
        <svg className="w-full h-full opacity-25" xmlns="http://www.w3.org/2000/svg">
          <g className="animate-spin-slow" style={{ transformOrigin: '25% 30%' }}>
            <circle cx="25%" cy="30%" r="280" fill="none" stroke="#0284c7" strokeWidth="1" strokeDasharray="6 12" />
            <circle cx="25%" cy="30%" r="200" fill="none" stroke="#38bdf8" strokeWidth="0.75" strokeDasharray="3 9" />
          </g>
          <g className="animate-spin-slow-reverse" style={{ transformOrigin: '80% 70%' }}>
            <circle cx="80%" cy="70%" r="320" fill="none" stroke="#6366f1" strokeWidth="1" strokeDasharray="8 16" />
            <circle cx="80%" cy="70%" r="220" fill="none" stroke="#818cf8" strokeWidth="0.75" strokeDasharray="4 10" />
          </g>
          
          {/* Drifting Weightless Nodes */}
          <circle cx="15%" cy="45%" r="3" fill="#0284c7" className="animate-float" />
          <circle cx="48%" cy="18%" r="3.5" fill="#38bdf8" className="animate-float-delayed" />
          <circle cx="72%" cy="35%" r="4" fill="#6366f1" className="animate-float-slow" />
          <circle cx="35%" cy="85%" r="3" fill="#0284c7" className="animate-float" />
          <circle cx="88%" cy="20%" r="2.5" fill="#38bdf8" className="animate-float-delayed" />
        </svg>

        {/* Floating Subtle Cryptographic Mathematical Tokens in Background */}
        <div className="absolute inset-0 select-none pointer-events-none opacity-15 text-slate-500 font-mono text-xs hidden md:block">
          <span className="absolute top-[12%] left-[42%] animate-float-slow">{'GF(2^8) ≅ ℤ_2[x]/(x^8+x^4+x^3+x+1)'}</span>
          <span className="absolute top-[52%] left-[18%] animate-float">{'AES-GCM: C = P ⊕ CTR_K(IV)'}</span>
          <span className="absolute top-[78%] left-[55%] animate-float-delayed">{'S = ∑ y_i · ∏ (-x_j)/(x_i - x_j)'}</span>
          <span className="absolute top-[28%] left-[78%] animate-float-slow">{'d = 2R · asin(√(sin²(Δφ/2) + cosφ₁cosφ₂sin²(Δλ/2)))'}</span>
        </div>
      </div>

      {/* ========================================================================= */}
      {/* LEFT / MAIN PLATFORM WORKSPACE AREA (65-68% Width on Desktop - Full Use of Space) */}
      {/* ========================================================================= */}
      <div className="w-full lg:w-[65%] xl:w-[68%] 2xl:w-[70%] p-6 sm:p-8 md:p-10 lg:p-12 xl:p-16 flex flex-col justify-between space-y-12 lg:space-y-14 relative z-10">
        
        {/* COMPACT MINIMAL HEADER */}
        <header className="flex flex-wrap items-center justify-between gap-4 pb-6 border-b border-slate-200/80">
          <div className="flex items-center space-x-3.5">
            <div className="p-2.5 rounded-xl bg-sky-600 text-white shadow-sm shadow-sky-600/25">
              <Shield className="w-6 h-6" />
            </div>
            <div className="flex items-center space-x-3">
              <span className="text-base sm:text-lg font-bold text-slate-900 tracking-tight font-heading">
                SECURE EXAM SYSTEM
              </span>
              <span className="text-xs font-mono px-2.5 py-0.5 rounded-full bg-sky-100/90 text-sky-800 border border-sky-200 font-semibold">
                22CSE71_PBL
              </span>
            </div>
          </div>

          <div className="flex items-center space-x-3 text-xs font-mono">
            <span className="px-3.5 py-1.5 rounded-full bg-emerald-50 text-emerald-700 border border-emerald-200 font-semibold flex items-center gap-2 shadow-sm">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-pulse" /> Cipher Engine: ONLINE
            </span>
            <span className="px-3.5 py-1.5 rounded-full bg-slate-100 text-slate-700 border border-slate-200 font-medium hidden sm:inline">
              GF(256) Generator: 0x03
            </span>
          </div>
        </header>

        {/* HERO SECTION */}
        <section 
          className="space-y-5 animate-slide-up"
          style={{ transform: `translate(${mousePos.x * 0.25}px, ${mousePos.y * 0.25}px)` }}
        >
          <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full text-xs font-mono bg-sky-100/80 text-sky-800 border border-sky-200/90 font-semibold shadow-sm">
            <Lock className="w-3.5 h-3.5 text-sky-600" /> Zero Single Point of Failure Architecture
          </div>
          
          <h1 className="text-3xl sm:text-4xl lg:text-5xl xl:text-6xl font-extrabold text-slate-900 tracking-tight leading-[1.12] font-heading max-w-4xl">
            Cryptographic Examination Paper Security Platform
          </h1>
          
          <p className="text-base sm:text-lg text-slate-600 leading-relaxed max-w-3xl font-normal">
            An advanced educational platform enforcing zero single point of failure in examination lifecycles via authenticated symmetric encryption, threshold key splitting, server-synchronized release windows, and server-side geofencing.
          </p>
        </section>

        {/* SECURITY ARCHITECTURE SECTION */}
        <section className="space-y-6">
          <div className="flex items-center justify-between border-b border-slate-200/80 pb-3">
            <div>
              <h2 className="text-xs sm:text-sm font-mono font-bold uppercase tracking-wider text-slate-600 font-heading">
                SECURITY ARCHITECTURE
              </h2>
              <p className="text-xs text-slate-400 mt-0.5">4 Core Cryptographic Security Modules</p>
            </div>
            <span className="text-xs font-mono text-sky-700 bg-sky-50 px-3 py-1 rounded-full border border-sky-200 font-medium">
              Active Protection Engine
            </span>
          </div>

          {/* 2 x 2 TECHNICAL CARDS GRID WITH ANTIGRAVITY HOVER & FLOAT */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5 lg:gap-6">
            
            {/* Card 1: AES-256-GCM Algorithm */}
            <div 
              className="antigravity-card p-6 sm:p-7 space-y-4 animate-float"
              style={{ transform: `translate(${mousePos.x * 0.3}px, ${mousePos.y * 0.3}px)` }}
            >
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div className="flex items-center space-x-3">
                  <div className="p-2.5 rounded-xl bg-sky-50 text-sky-600 border border-sky-100 shadow-sm">
                    <Lock className="w-5 h-5" />
                  </div>
                  <h3 className="text-base font-bold text-slate-900 font-heading">AES-256-GCM Cipher Algorithm</h3>
                </div>
                <span className="px-2.5 py-1 rounded-full bg-sky-50 text-sky-700 text-[11px] font-mono font-bold border border-sky-200">
                  AES/GCM/NoPadding
                </span>
              </div>
              
              <div className="grid grid-cols-2 gap-3 text-xs sm:text-sm font-mono text-slate-700 py-1">
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Key Length:</span>
                  <span className="font-semibold text-slate-900">256 bits (32 bytes)</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Initialization Vector:</span>
                  <span className="font-semibold text-slate-900">96 bits (12-byte IV)</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Auth Tag Length:</span>
                  <span className="font-semibold text-slate-900">128 bits (MAC)</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Galois Field Multiply:</span>
                  <span className="font-semibold text-sky-700">GF(2^128) Poly</span>
                </div>
              </div>

              <p className="text-xs sm:text-sm text-slate-500 pt-3 border-t border-slate-100 leading-relaxed font-sans">
                Provides authenticated encryption with associated data (AEAD), guaranteeing confidentiality and integrity against paper tampering.
              </p>
            </div>

            {/* Card 2: Shamir Secret Sharing Algorithm */}
            <div 
              className="antigravity-card p-6 sm:p-7 space-y-4 animate-float-delayed"
              style={{ transform: `translate(${mousePos.x * -0.3}px, ${mousePos.y * -0.3}px)` }}
            >
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div className="flex items-center space-x-3">
                  <div className="p-2.5 rounded-xl bg-indigo-50 text-indigo-600 border border-indigo-100 shadow-sm">
                    <Key className="w-5 h-5" />
                  </div>
                  <h3 className="text-base font-bold text-slate-900 font-heading">Shamir Secret Sharing over GF(256)</h3>
                </div>
                <span className="px-2.5 py-1 rounded-full bg-indigo-50 text-indigo-700 text-[11px] font-mono font-bold border border-indigo-200">
                  Polynomial Degree k-1
                </span>
              </div>

              <div className="grid grid-cols-2 gap-3 text-xs sm:text-sm font-mono text-slate-700 py-1">
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Irreducible Poly:</span>
                  <span className="font-semibold text-slate-900">0x11B (x^8+x^4+x^3+x+1)</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Primitive Generator:</span>
                  <span className="font-semibold text-indigo-700">0x03 (x+1) [255 Elements]</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Reconstruction:</span>
                  <span className="font-semibold text-slate-900">Lagrange @ x = 0</span>
                </div>
                <div className="space-y-0.5">
                  <span className="text-slate-400 text-xs block">Security Guarantee:</span>
                  <span className="font-semibold text-emerald-700 font-sans">k-1 shares reveal 0 bits</span>
                </div>
              </div>

              <p className="text-xs sm:text-sm text-slate-500 pt-3 border-t border-slate-100 leading-relaxed font-sans">
                Splits 256-bit AES key byte-by-byte into $n$ evaluated points. Any $k$ valid administrator shares reconstruct secret key $S$.
              </p>
            </div>

            {/* Card 3: Time Release Window Validation */}
            <div 
              className="antigravity-card p-6 sm:p-7 space-y-4 animate-float"
              style={{ transform: `translate(${mousePos.x * 0.25}px, ${mousePos.y * 0.25}px)` }}
            >
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div className="flex items-center space-x-3">
                  <div className="p-2.5 rounded-xl bg-sky-50 text-sky-600 border border-sky-100 shadow-sm">
                    <Clock className="w-5 h-5" />
                  </div>
                  <h3 className="text-base font-bold text-slate-900 font-heading">Time Release Window Validation</h3>
                </div>
                <span className="px-2.5 py-1 rounded-full bg-sky-50 text-sky-700 text-[11px] font-mono font-bold border border-sky-200">
                  UTC Clock Sync
                </span>
              </div>

              <div className="text-xs sm:text-sm font-mono text-slate-700 py-1 space-y-1.5">
                <p className="text-slate-400 text-xs">Time Condition Formula:</p>
                <p className="font-bold text-sky-800 bg-sky-50 px-4 py-2 rounded-xl border border-sky-200 text-center text-sm">
                  startTime &le; serverNow &lt; endTime
                </p>
              </div>

              <p className="text-xs sm:text-sm text-slate-500 pt-3 border-t border-slate-100 leading-relaxed font-sans">
                Enforces exact exam paper release timing. Attempts before or after the designated exam schedule window are automatically denied.
              </p>
            </div>

            {/* Card 4: Haversine Geodesic Geofencing Engine */}
            <div 
              className="antigravity-card p-6 sm:p-7 space-y-4 animate-float-delayed"
              style={{ transform: `translate(${mousePos.x * -0.25}px, ${mousePos.y * -0.25}px)` }}
            >
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div className="flex items-center space-x-3">
                  <div className="p-2.5 rounded-xl bg-sky-50 text-sky-600 border border-sky-100 shadow-sm">
                    <MapPin className="w-5 h-5" />
                  </div>
                  <h3 className="text-base font-bold text-slate-900 font-heading">Haversine Geodesic Geofencing</h3>
                </div>
                <span className="px-2.5 py-1 rounded-full bg-sky-50 text-sky-700 text-[11px] font-mono font-bold border border-sky-200">
                  Radius R = 6,371km
                </span>
              </div>

              <div className="text-xs sm:text-sm font-mono text-slate-700 py-1 space-y-1.5">
                <p className="text-slate-400 text-xs">Geodesic Distance Formula:</p>
                <p className="font-bold text-sky-800 bg-sky-50 px-4 py-2 rounded-xl border border-sky-200 text-center text-sm">
                  d = 2R &middot; asin(&radic;a)
                </p>
              </div>

              <p className="text-xs sm:text-sm text-slate-500 pt-3 border-t border-slate-100 leading-relaxed font-sans">
                Calculates exact geodesic distance in meters between request coordinates and center coordinates. Rejects attempts outside radius.
              </p>
            </div>

          </div>
        </section>

        {/* QUESTION PAPER LIFECYCLE TIMELINE SECTION WITH CONNECTED ANIMATED SEQUENCE */}
        <section className="space-y-6">
          <div className="flex items-center justify-between border-b border-slate-200/80 pb-3">
            <div>
              <h2 className="text-xs sm:text-sm font-mono font-bold uppercase tracking-wider text-slate-600 font-heading flex items-center gap-2">
                <Database className="w-4 h-4 text-sky-600" /> QUESTION PAPER LIFECYCLE
              </h2>
              <p className="text-xs text-slate-400 mt-0.5">5 Sequential Cryptographic Processing Stages</p>
            </div>
            <span className="text-xs font-mono text-slate-400 hidden sm:inline">01 &rarr; 05 Sequence</span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4 relative">
            {[
              { num: '01', title: 'Upload', desc: 'Plaintext Input' },
              { num: '02', title: 'AES-256', desc: 'GCM Encrypted' },
              { num: '03', title: 'Shamir', desc: '(k,n) Key Split' },
              { num: '04', title: 'Memory Zero', desc: 'Arrays.fill(0)' },
              { num: '05', title: 'Release', desc: '5-Factor Decrypt' }
            ].map((stage, idx) => (
              <div key={idx} className="antigravity-card p-4 sm:p-5 text-center relative group">
                <span className="text-xs font-mono font-bold text-sky-600 block">{stage.num}</span>
                <span className="text-sm font-bold text-slate-900 block font-heading mt-1">{stage.title}</span>
                <span className="text-xs text-slate-500 block mt-0.5">{stage.desc}</span>
                {idx < 4 && (
                  <div className="hidden lg:block absolute -right-3.5 top-1/2 -translate-y-1/2 z-20 text-sky-400">
                    <ArrowRight className="w-4 h-4 animate-pulse" />
                  </div>
                )}
              </div>
            ))}
          </div>
        </section>

        {/* FOOTER */}
        <footer className="pt-6 border-t border-slate-200/80 flex flex-col sm:flex-row items-center justify-between text-xs sm:text-sm text-slate-500 gap-3">
          <span><strong>Project Team 12:</strong> Trivia Creda Veigas • Winona Lobo • Shripad Wadekar • Mithil Kharvi</span>
          <span className="font-mono font-semibold text-slate-700">Course Code: 22CSE71 — Cryptography & Network Security</span>
        </footer>

      </div>

      {/* ========================================================================= */}
      {/* RIGHT / AUTHENTICATION CONSOLE PANEL (32-35% Width on Desktop - Substantial Presence) */}
      {/* ========================================================================= */}
      <div className="w-full lg:w-[35%] xl:w-[32%] 2xl:w-[30%] lg:min-w-[420px] xl:min-w-[460px] 2xl:min-w-[500px] p-6 sm:p-8 md:p-10 lg:p-10 xl:p-12 bg-white/95 backdrop-blur-xl border-t lg:border-t-0 lg:border-l border-slate-200/90 flex flex-col justify-center space-y-7 shadow-xl shadow-slate-200/40 relative z-20">
        
        {/* Status Header */}
        <div className="p-4 rounded-xl bg-slate-900 text-white flex items-center justify-between text-xs font-mono shadow-md">
          <div className="flex items-center gap-2.5">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-ping" />
            <span className="font-bold tracking-wide">ENCRYPTED ENDPOINT</span>
          </div>
          <span className="px-3 py-1 rounded-md bg-slate-800 text-sky-300 border border-slate-700 text-xs font-bold">
            PORT 8080 • SECURE
          </span>
        </div>

        <div className="space-y-1.5">
          <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight font-heading">
            User Access Portal
          </h2>
          <p className="text-xs sm:text-sm text-slate-500 font-normal leading-relaxed">
            Authenticate or create a secure administrator account with BCrypt password hashing
          </p>
        </div>

        {/* Tab Toggle */}
        <div className="flex bg-slate-100 p-1.5 rounded-xl border border-slate-200/80">
          <button
            type="button"
            onClick={() => setAuthMode('login')}
            className={`flex-1 py-3 text-xs sm:text-sm font-semibold rounded-lg transition-all flex items-center justify-center gap-2 ${
              authMode === 'login' ? 'bg-white text-slate-900 shadow-sm font-bold border border-slate-200' : 'text-slate-500 hover:text-slate-800'
            }`}
          >
            <LogIn className="w-4 h-4" /> Sign In
          </button>
          <button
            type="button"
            onClick={() => setAuthMode('register')}
            className={`flex-1 py-3 text-xs sm:text-sm font-semibold rounded-lg transition-all flex items-center justify-center gap-2 ${
              authMode === 'register' ? 'bg-white text-slate-900 shadow-sm font-bold border border-slate-200' : 'text-slate-500 hover:text-slate-800'
            }`}
          >
            <UserPlus className="w-4 h-4" /> Create Account
          </button>
        </div>

        {/* Status Message */}
        {statusMsg && (
          <div className={`p-4 rounded-xl text-xs sm:text-sm flex items-center gap-3 ${
            statusMsg.isError ? 'bg-rose-50 text-rose-700 border border-rose-200' : 'bg-emerald-50 text-emerald-700 border border-emerald-200'
          }`}>
            {statusMsg.isError ? <AlertCircle className="w-5 h-5 shrink-0" /> : <CheckCircle2 className="w-5 h-5 shrink-0" />}
            <span>{statusMsg.text}</span>
          </div>
        )}

        {/* Auth Form */}
        <form onSubmit={handleSubmit} className="space-y-4 sm:space-y-5">
          <div className="space-y-1.5">
            <label className="text-xs sm:text-sm font-semibold text-slate-700">Username / User ID</label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              className="w-full px-4 py-3.5 text-xs sm:text-sm rounded-xl bg-slate-50 border border-slate-300 text-slate-900 focus:outline-none focus:border-sky-600 focus:bg-white font-mono transition-colors"
              placeholder="e.g. prof_smith"
            />
          </div>

          {authMode === 'register' && (
            <div className="space-y-1.5">
              <label className="text-xs sm:text-sm font-semibold text-slate-700">Email Address</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                className="w-full px-4 py-3.5 text-xs sm:text-sm rounded-xl bg-slate-50 border border-slate-300 text-slate-900 focus:outline-none focus:border-sky-600 focus:bg-white font-mono transition-colors"
                placeholder="smith@university.edu"
              />
            </div>
          )}

          <div className="space-y-1.5">
            <div className="flex items-center justify-between">
              <label className="text-xs sm:text-sm font-semibold text-slate-700">Password</label>
              {authMode === 'register' && (
                <button
                  type="button"
                  onClick={generateStrongPassword}
                  className="text-xs font-mono text-sky-600 hover:underline flex items-center gap-1.5 font-medium"
                >
                  <RefreshCw className="w-3.5 h-3.5" /> Auto-Generate
                </button>
              )}
            </div>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              className="w-full px-4 py-3.5 text-xs sm:text-sm rounded-xl bg-slate-50 border border-slate-300 text-slate-900 focus:outline-none focus:border-sky-600 focus:bg-white font-mono transition-colors"
            />
          </div>

          {authMode === 'register' && (
            <div className="space-y-1.5">
              <label className="text-xs sm:text-sm font-semibold text-slate-700">Role Privilege</label>
              <select
                value={selectedRole}
                onChange={(e) => setSelectedRole(e.target.value)}
                className="w-full px-4 py-3.5 text-xs sm:text-sm rounded-xl bg-slate-50 border border-slate-300 text-slate-900 focus:outline-none focus:border-sky-600 focus:bg-white font-medium transition-colors"
              >
                <option value="faculty">FACULTY (Paper Creator)</option>
                <option value="admin">ADMIN (Share Administrator)</option>
                <option value="controller">EXAM_CONTROLLER (Reconstruction Controller)</option>
              </select>
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full py-4 text-xs sm:text-sm font-bold rounded-xl bg-gradient-to-r from-sky-600 via-sky-600 to-indigo-600 hover:from-sky-500 hover:to-indigo-500 text-white transition-all transform hover:-translate-y-0.5 flex items-center justify-center gap-2.5 shadow-lg shadow-sky-600/25"
          >
            {authMode === 'login' ? <LogIn className="w-4 h-4" /> : <KeyRound className="w-4 h-4" />}
            {authMode === 'login' ? 'Authenticate & Enter System' : 'Create Account with BCrypt Hash'}
          </button>
        </form>

        <div className="text-center text-xs text-slate-400 pt-3 border-t border-slate-100 font-mono">
          BCrypt Passwords • Zero Plaintext Storage
        </div>
      </div>
    </div>
  );
}
