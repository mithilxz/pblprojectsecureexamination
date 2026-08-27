import React, { useState, useRef } from 'react';
import { 
  Shield, 
  Key, 
  Clock, 
  MapPin, 
  CheckCircle2, 
  LogOut,
  Calendar,
  Unlock,
  Plus,
  FileText,
  Lock,
  Activity
} from 'lucide-react';

import { LoginScreen } from './components/LoginScreen';
import { EncryptWizardModal } from './components/EncryptWizardModal';
import { PaperHistoryView } from './components/PaperHistoryView';
import { AuditLogView } from './components/AuditLogView';

interface UserAuth {
  token: string;
  username: string;
  email: string;
  roles: string[];
}

interface SelectedFile {
  name: string;
  size: number;
  type: string;
  content: string;
}

export default function App() {
  const [auth, setAuth] = useState<UserAuth | null>(null);
  const [activeTab, setActiveTab] = useState<'history' | 'shares' | 'geofence' | 'exams' | 'audit'>('history');
  const [isWizardOpen, setIsWizardOpen] = useState<boolean>(false);
  const [selectedFile, setSelectedFile] = useState<SelectedFile | null>(null);
  const [papers, setPapers] = useState<any[]>([]);

  // Hidden File Input Ref
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  // Simulation state for Geofence & Reconstruction
  const [simResult, setSimResult] = useState<any>(null);

  if (!auth) {
    return <LoginScreen onLoginSuccess={setAuth} />;
  }

  // Trigger OS Native File Picker
  const handleEncryptButtonClick = () => {
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
      fileInputRef.current.click();
    }
  };

  // Process File Selection from System File Manager
  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = (event) => {
      const fileText = event.target?.result as string || '';
      setSelectedFile({
        name: file.name,
        size: file.size,
        type: file.type || 'application/octet-stream',
        content: fileText
      });
      setIsWizardOpen(true);
    };
    reader.readAsText(file);
  };

  const handleWizardSuccess = (newPaper: any) => {
    setPapers([newPaper, ...papers]);
    setActiveTab('history');
  };

  const handleSimulateReconstruction = (isGeofenceFail = false, isTimeFail = false, isShareFail = false) => {
    let shares = 3;
    let timeValid = !isTimeFail;
    let geofenceValid = !isGeofenceFail;

    if (isShareFail) shares = 1;
    const distMeters = geofenceValid ? 42.5 : 290450.0;

    if (!timeValid) {
      setSimResult({
        success: false,
        status: 'DENIED',
        message: 'TIME_WINDOW_VIOLATION: Attempt outside authorized schedule window',
        timeValid: false,
        geofenceValid: true,
        sharesSubmitted: shares,
        thresholdK: 3,
        calculatedDistanceMeters: 42.5
      });
      return;
    }

    if (!geofenceValid) {
      setSimResult({
        success: false,
        status: 'DENIED',
        message: `GEOFENCE_VIOLATION: User location is ${distMeters.toFixed(1)}m away from center`,
        timeValid: true,
        geofenceValid: false,
        sharesSubmitted: shares,
        thresholdK: 3,
        calculatedDistanceMeters: distMeters
      });
      return;
    }

    if (shares < 3) {
      setSimResult({
        success: false,
        status: 'DENIED',
        message: `THRESHOLD_VIOLATION: Insufficient shares. Submitted: ${shares}, Required k: 3`,
        timeValid: true,
        geofenceValid: true,
        sharesSubmitted: shares,
        thresholdK: 3,
        calculatedDistanceMeters: 42.5
      });
      return;
    }

    setSimResult({
      success: true,
      status: 'SUCCESS',
      message: 'Question paper successfully reconstructed and decrypted!',
      timeValid: true,
      geofenceValid: true,
      sharesSubmitted: shares,
      thresholdK: 3,
      calculatedDistanceMeters: 42.5,
      decryptedContent: 'CONFIDENTIAL FINAL EXAMINATION 2026\nSubject: Cryptography & Network Security (22CSE71)\nQ1: Formulate Shamir Secret Sharing over GF(256).'
    });
  };

  return (
    <div className="w-full min-h-screen bg-gradient-to-br from-sky-200/50 via-slate-100/90 to-indigo-100/60 text-slate-900 flex flex-col font-sans relative overflow-hidden">
      
      {/* Background Encrypted Data Circuit Path */}
      <div className="absolute inset-0 pointer-events-none z-0 overflow-hidden">
        <svg className="w-full h-full" xmlns="http://www.w3.org/2000/svg">
          <path
            d="M 50 80 L 500 80 L 550 200 L 1200 200 L 1250 450 L 1600 450"
            fill="none"
            stroke="rgba(56, 189, 248, 0.5)"
            strokeWidth="2"
            className="animate-circuit"
          />
          <circle cx="550" cy="200" r="5" fill="#0284c7" className="animate-pulse-glow" />
          <circle cx="1250" cy="450" r="6" fill="#6366f1" className="animate-pulse-glow" />
        </svg>
      </div>

      {/* Hidden Native File Input */}
      <input
        type="file"
        ref={fileInputRef}
        onChange={handleFileSelect}
        accept=".pdf,.docx,.txt,.json,.doc,.paper"
        className="hidden"
      />

      {/* Top Header Bar - Full Viewport Width */}
      <header className="w-full border-b border-sky-300 bg-white/95 backdrop-blur-md sticky top-0 z-40 shadow-sm">
        <div className="w-full px-6 md:px-12 h-20 flex items-center justify-between">
          <div className="flex items-center space-x-4">
            <div className="p-2.5 rounded-xl bg-gradient-to-tr from-sky-500 to-indigo-600 shadow-md shadow-sky-500/20 text-white font-bold">
              <Shield className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-lg font-extrabold tracking-tight text-slate-900 flex items-center gap-2">
                SECURE EXAM SYSTEM
                <span className="px-2.5 py-0.5 text-xs font-mono font-semibold rounded-full bg-sky-100 text-sky-800 border border-sky-300">
                  22CSE71 PBL
                </span>
              </h1>
              <p className="text-xs text-slate-500">Team 12 • Cryptography & Network Security Forum</p>
            </div>
          </div>

          <div className="flex items-center space-x-6">
            <div className="hidden lg:flex items-center space-x-3 text-xs font-mono">
              <span className="px-3 py-1 rounded-full bg-emerald-100 text-emerald-800 border border-emerald-300 font-bold flex items-center gap-1.5 shadow-sm">
                <Activity className="w-3.5 h-3.5 text-emerald-600 animate-pulse" /> AES Engine: ONLINE
              </span>
              <span className="px-3 py-1 rounded-full bg-sky-100 text-sky-800 border border-sky-300 font-medium">
                GF(256) Generator: 0x03
              </span>
            </div>

            <div className="flex items-center space-x-3 pl-4 border-l border-sky-300">
              <span className="text-xs font-mono text-sky-800 bg-sky-50 px-3 py-1 rounded-full border border-sky-200 font-semibold">
                {auth.username} ({auth.roles.join(', ')})
              </span>
              <button 
                onClick={() => setAuth(null)}
                className="inline-flex items-center gap-1.5 text-xs font-medium px-3.5 py-1.5 rounded-lg bg-rose-50 text-rose-700 hover:bg-rose-100 border border-rose-200 transition-all"
              >
                <LogOut className="w-3.5 h-3.5" /> Logout
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Workspace Hero Area - Full Viewport Width */}
      <main className="w-full px-6 md:px-12 py-8 flex-1 flex flex-col space-y-8 relative z-10">
        
        {/* Full-Width Responsive Hero Banner */}
        <section className="w-full bg-white p-8 md:p-10 rounded-3xl border border-sky-300 shadow-md shadow-sky-500/5 flex flex-col md:flex-row items-center justify-between gap-8 relative overflow-hidden">
          <div className="space-y-3 max-w-3xl">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono bg-sky-100 text-sky-800 border border-sky-300 font-semibold">
              <Lock className="w-3.5 h-3.5 text-sky-600" /> Zero Single Point of Failure Architecture
            </div>
            <h2 className="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">
              Cryptographic Examination Paper Security Platform
            </h2>
            <p className="text-xs md:text-sm text-slate-600 leading-relaxed">
              Guarding sensitive examination papers through multi-layered security. Upload any paper to encrypt via 
              <span className="font-mono text-sky-800 font-bold bg-sky-50 px-2 py-0.5 rounded border border-sky-200 mx-1">AES-256-GCM</span>, divide keys via 
              <span className="font-mono text-indigo-800 font-bold bg-indigo-50 px-2 py-0.5 rounded border border-indigo-200 mx-1">Shamir Secret Sharing</span>, and enforce release under time and geofence bounds.
            </p>
          </div>

          {/* Prominent Action Button Card */}
          <button
            onClick={handleEncryptButtonClick}
            className="group w-full md:w-auto shrink-0 bg-gradient-to-r from-sky-500 via-sky-600 to-indigo-600 text-white p-6 md:p-8 rounded-2xl shadow-lg shadow-sky-500/25 hover:shadow-xl hover:shadow-sky-500/35 flex items-center justify-center space-x-4 transition-all duration-300 transform hover:-translate-y-0.5 cursor-pointer"
          >
            <div className="w-14 h-14 rounded-xl bg-white/20 backdrop-blur-md flex items-center justify-center font-bold text-2xl group-hover:scale-110 transition-transform">
              <Plus className="w-8 h-8 text-white" />
            </div>
            <div className="text-left">
              <h3 className="text-lg font-extrabold tracking-wider uppercase">
                + Encrypt Your File
              </h3>
              <p className="text-xs text-sky-100 font-mono mt-0.5">
                Opens System File Manager
              </p>
            </div>
          </button>
        </section>

        {/* Feature Navigation Tabs */}
        <section className="w-full space-y-6">
          <div className="w-full border-b border-sky-300">
            <div className="flex space-x-2">
              {[
                { id: 'history', label: 'History', icon: Clock },
                { id: 'shares', label: 'Shares', icon: Key },
                { id: 'geofence', label: 'Geofence', icon: MapPin },
                { id: 'exams', label: 'Examinations', icon: Calendar },
                { id: 'audit', label: 'Audit Logs', icon: FileText }
              ].map(tab => {
                const Icon = tab.icon;
                return (
                  <button
                    key={tab.id}
                    onClick={() => setActiveTab(tab.id as any)}
                    className={`py-3 px-6 text-xs font-bold border-b-2 flex items-center gap-2 transition-all ${
                      activeTab === tab.id
                        ? 'border-sky-500 text-sky-800 bg-white shadow-sm rounded-t-xl font-bold'
                        : 'border-transparent text-slate-600 hover:text-slate-900'
                    }`}
                  >
                    <Icon className="w-4 h-4 text-sky-600" /> {tab.label}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Active Feature View Container */}
          <div className="w-full pt-2">
            {activeTab === 'history' && <PaperHistoryView papers={papers} />}
            {activeTab === 'audit' && <AuditLogView />}

            {activeTab === 'shares' && (
              <div className="w-full bg-white p-6 md:p-8 rounded-2xl border border-sky-300 shadow-sm space-y-4">
                <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2 font-heading">
                  <Key className="w-5 h-5 text-sky-600" /> Vaulted Administrator Shares & Designations
                </h3>
                <p className="text-xs md:text-sm text-slate-500">
                  Secret shares evaluated over GF(256) assigned to verified administrator emails & work designations (At least 3 required)
                </p>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 pt-2">
                  {[
                    { share: 'Share #1', admin: 'alice@univ.edu', role: 'Dean of Examinations' },
                    { share: 'Share #2', admin: 'bob@univ.edu', role: 'Chief Exam Controller' },
                    { share: 'Share #3', admin: 'charlie@univ.edu', role: 'HOD Computer Science' }
                  ].map((s, i) => (
                    <div key={i} className="p-4 rounded-xl bg-sky-50/70 border border-sky-200 text-xs md:text-sm space-y-1">
                      <div className="flex items-center justify-between">
                        <span className="font-bold text-sky-800 font-mono">{s.share}</span>
                        <span className="px-2 py-0.5 rounded bg-emerald-100 text-emerald-800 border border-emerald-300 text-[10px] font-bold">VAULTED</span>
                      </div>
                      <p className="font-semibold text-slate-900 font-mono">{s.admin}</p>
                      <p className="text-xs text-slate-600 font-medium">{s.role}</p>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {activeTab === 'geofence' && (
              <div className="w-full bg-white p-6 md:p-8 rounded-2xl border border-sky-300 shadow-sm space-y-4">
                <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2">
                  <MapPin className="w-5 h-5 text-sky-600" /> Geofence Location Bounds (Haversine Formula)
                </h3>
                <p className="text-xs text-slate-500">
                  Server-validated geographic bounds for reconstruction authorization
                </p>
                <div className="p-4 rounded-xl bg-sky-50/60 border border-sky-200 text-xs font-mono space-y-1 text-slate-700">
                  <p>Center Coordinates: (12.9716, 77.5946) [Bengaluru Exam Center]</p>
                  <p>Allowed Radius: 500 meters</p>
                  <p>Validation Formula: Haversine Geodesic Radius Calculation</p>
                </div>
              </div>
            )}

            {activeTab === 'exams' && (
              <div className="w-full bg-white p-6 md:p-8 rounded-2xl border border-sky-300 shadow-sm space-y-4">
                <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2 font-heading">
                  <Calendar className="w-5 h-5 text-sky-600" /> Active Examination Release Schedules & Auto-Mail Timers
                </h3>
                <p className="text-xs md:text-sm text-slate-500">
                  Server-controlled release schedule with 10-minute prior automatic password mail dispatch
                </p>
                <div className="p-5 rounded-xl bg-sky-50/70 border border-sky-200 text-xs md:text-sm space-y-3 text-slate-700">
                  <div className="flex items-center justify-between border-b border-sky-200 pb-2">
                    <span className="font-bold text-sky-900 font-heading text-sm">22CSE71 Cryptography & Network Security Final Exam</span>
                    <span className="px-2.5 py-0.5 rounded-full bg-emerald-100 text-emerald-800 border border-emerald-300 font-mono text-xs font-bold">
                      SCHEDULED
                    </span>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 font-mono text-xs">
                    <div>
                      <span className="text-slate-500 block">Exam Start Time:</span>
                      <span className="font-bold text-slate-900">09:30 AM (2026-08-26)</span>
                    </div>
                    <div>
                      <span className="text-slate-500 block">Exam End Time:</span>
                      <span className="font-bold text-slate-900">12:30 PM</span>
                    </div>
                    <div>
                      <span className="text-amber-800 font-bold block">10-Min Pre-Exam Auto-Mail:</span>
                      <span className="font-bold text-amber-900">09:20 AM (Auto Dispatch)</span>
                    </div>
                  </div>
                </div>
              </div>
            )}
          </div>
        </section>

        {/* Multi-Factor Reconstruction Simulator */}
        <section className="w-full bg-white p-6 md:p-8 rounded-2xl border border-sky-300 shadow-sm space-y-6">
          <div className="border-b border-slate-100 pb-4">
            <h3 className="text-xl font-bold text-slate-900 tracking-tight flex items-center gap-2">
              <Unlock className="w-5 h-5 text-sky-600" />
              Controlled Paper Access & Reconstruction Simulator
            </h3>
            <p className="text-xs text-slate-500 mt-1">
              Evaluates the 5-Factor Security Condition (User Auth + Role + Time Window + Geofence + Threshold k)
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <button
              onClick={() => handleSimulateReconstruction(false, false, false)}
              className="p-3.5 rounded-xl bg-emerald-50 text-emerald-700 border border-emerald-200 text-xs font-bold hover:bg-emerald-100 flex items-center justify-center gap-1.5 transition-colors shadow-sm"
            >
              <CheckCircle2 className="w-4 h-4 text-emerald-600" /> All 5 Factors Valid
            </button>
            <button
              onClick={() => handleSimulateReconstruction(true, false, false)}
              className="p-3.5 rounded-xl bg-rose-50 text-rose-700 border border-rose-200 text-xs font-bold hover:bg-rose-100 flex items-center justify-center gap-1.5 transition-colors shadow-sm"
            >
              <MapPin className="w-4 h-4 text-rose-600" /> Fail Geofence (Chennai)
            </button>
            <button
              onClick={() => handleSimulateReconstruction(false, true, false)}
              className="p-3.5 rounded-xl bg-amber-50 text-amber-700 border border-amber-200 text-xs font-bold hover:bg-amber-100 flex items-center justify-center gap-1.5 transition-colors shadow-sm"
            >
              <Clock className="w-4 h-4 text-amber-600" /> Fail Time Window
            </button>
            <button
              onClick={() => handleSimulateReconstruction(false, false, true)}
              className="p-3.5 rounded-xl bg-indigo-50 text-indigo-700 border border-indigo-200 text-xs font-bold hover:bg-indigo-100 flex items-center justify-center gap-1.5 transition-colors shadow-sm"
            >
              <Key className="w-4 h-4 text-indigo-600" /> Fail Threshold (1 Share)
            </button>
          </div>

          {simResult && (
            <div className={`p-6 rounded-2xl border space-y-3 ${
              simResult.success ? 'bg-emerald-50/80 border-emerald-200' : 'bg-rose-50/80 border-rose-200'
            }`}>
              <div className="flex items-center justify-between text-xs font-bold">
                <span className={simResult.success ? 'text-emerald-700' : 'text-rose-700'}>
                  STATUS: {simResult.status}
                </span>
                <span className="text-slate-600">Distance: {simResult.calculatedDistanceMeters.toFixed(1)}m</span>
              </div>
              <p className="text-xs text-slate-700">{simResult.message}</p>
              {simResult.decryptedContent && (
                <pre className="p-4 rounded-xl bg-slate-900 text-xs font-mono text-emerald-400 border border-slate-800">
                  {simResult.decryptedContent}
                </pre>
              )}
            </div>
          )}
        </section>
      </main>

      {/* Guided 5-Step Encrypt Wizard Modal */}
      <EncryptWizardModal
        isOpen={isWizardOpen}
        onClose={() => setIsWizardOpen(false)}
        onSuccess={handleWizardSuccess}
        selectedFile={selectedFile}
      />
    </div>
  );
}
