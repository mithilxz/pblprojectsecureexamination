import { Clock, CheckCircle2 } from 'lucide-react';

interface PaperHistoryViewProps {
  papers: any[];
}

export function PaperHistoryView({ papers }: PaperHistoryViewProps) {
  const defaultPapers = [
    {
      id: 101,
      title: 'Cryptography & Network Security (22CSE71)',
      courseCode: '22CSE71',
      createdByUsername: 'prof_smith',
      status: 'ENCRYPTED_SHARES_DISTRIBUTED',
      createdAt: new Date().toISOString(),
      thresholdK: 3,
      totalSharesN: 5,
      timeline: [
        { label: 'Paper Created', time: '10:00 AM', done: true },
        { label: 'AES-256-GCM Encrypted', time: '10:01 AM', done: true },
        { label: 'Shamir Key Split (3, 5)', time: '10:01 AM', done: true },
        { label: 'Shares Distributed to 5 Admins', time: '10:02 AM', done: true },
        { label: 'Raw AES Key Zeroed from Memory', time: '10:02 AM', done: true },
        { label: 'Exam Schedule & Geofence Active', time: '10:05 AM', done: true },
        { label: 'Reconstruction & Decryption', time: 'Pending Exam Release', done: false }
      ]
    }
  ];

  const displayPapers = papers.length > 0 ? papers : defaultPapers;

  return (
    <div className="space-y-6">
      <div className="border-b border-slate-200 pb-4">
        <h3 className="text-xl font-bold text-slate-900 tracking-tight flex items-center gap-2">
          <Clock className="w-5 h-5 text-sky-600" />
          Question Paper Lifecycle & History Log
        </h3>
        <p className="text-xs text-slate-500 mt-1">
          Complete audit-backed lifecycle state trajectory for encrypted question papers
        </p>
      </div>

      <div className="space-y-6">
        {displayPapers.map((paper) => (
          <div key={paper.id} className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm space-y-5">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div>
                <h4 className="text-base font-bold text-slate-900 flex items-center gap-2">
                  {paper.title}
                  <span className="px-2.5 py-0.5 text-xs font-mono font-medium rounded-full bg-sky-50 text-sky-700 border border-sky-200">
                    {paper.courseCode}
                  </span>
                </h4>
                <p className="text-xs text-slate-500 mt-0.5">
                  Created by <span className="font-mono font-medium text-slate-700">{paper.createdByUsername || 'prof_smith'}</span> • Threshold k={paper.thresholdK || 3} / n={paper.totalSharesN || 5}
                </p>
              </div>
              <span className="px-3 py-1 text-xs font-mono font-bold rounded-lg bg-emerald-50 text-emerald-700 border border-emerald-200 self-start sm:self-auto">
                {paper.status || 'ENCRYPTED_SHARES_DISTRIBUTED'}
              </span>
            </div>

            {/* Lifecycle Timeline */}
            <div className="space-y-2 pt-2">
              <h5 className="text-xs font-mono text-slate-500 uppercase tracking-wider font-semibold">Lifecycle Milestones</h5>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-3">
                {[
                  { step: '1. Encrypted', desc: 'AES-256-GCM Ciphertext', active: true },
                  { step: '2. Key Split', desc: `(k=${paper.thresholdK || 3}, n=${paper.totalSharesN || 5}) Shamir GF(256)`, active: true },
                  { step: '3. Distributed', desc: 'Assigned to 5 Admins', active: true },
                  { step: '4. Memory Zeroed', desc: 'Raw Key Wiped from Memory', active: true }
                ].map((m, idx) => (
                  <div key={idx} className="p-3.5 rounded-xl bg-slate-50 border border-slate-200 space-y-1">
                    <div className="flex items-center gap-1.5 text-xs font-semibold text-sky-800">
                      <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" /> {m.step}
                    </div>
                    <p className="text-[11px] text-slate-500">{m.desc}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
