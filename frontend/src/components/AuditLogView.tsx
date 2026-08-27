import { FileText } from 'lucide-react';

export function AuditLogView() {
  const auditLogs = [
    {
      id: 1,
      timestamp: '2026-08-25 12:00:01',
      user: 'prof_smith',
      role: 'FACULTY',
      action: 'QUESTION_PAPER_ENCRYPTED',
      details: 'Paper "22CSE71 Midterm" encrypted via AES-256-GCM (IV 12 bytes, Tag 128 bits)',
      status: 'SUCCESS'
    },
    {
      id: 2,
      timestamp: '2026-08-25 12:00:02',
      user: 'SYSTEM',
      role: 'SYSTEM',
      action: 'SHAMIR_SHARES_GENERATED',
      details: 'Symmetric key split into 5 shares (threshold k=3) over GF(256)',
      status: 'SUCCESS'
    },
    {
      id: 3,
      timestamp: '2026-08-25 12:00:02',
      user: 'SYSTEM',
      role: 'SYSTEM',
      action: 'RAW_KEY_MEMORY_ZEROED',
      details: 'Plaintext 256-bit AES key bytes overwritten with zero bytes in heap memory',
      status: 'SUCCESS'
    },
    {
      id: 4,
      timestamp: '2026-08-25 12:05:10',
      user: 'controller_jane',
      role: 'EXAM_CONTROLLER',
      action: 'RECONSTRUCTION_ATTEMPT_DENIED',
      details: 'GEOFENCE_VIOLATION: User location (13.0827, 80.2707) 290.4 km away from exam center',
      status: 'DENIED'
    },
    {
      id: 5,
      timestamp: '2026-08-25 12:10:00',
      user: 'controller_jane',
      role: 'EXAM_CONTROLLER',
      action: 'RECONSTRUCTION_SUCCESS',
      details: 'All 5 factors satisfied (Time, Geofence < 50m, 3/3 Shares). Paper reconstructed & decrypted.',
      status: 'SUCCESS'
    }
  ];

  return (
    <div className="space-y-6">
      <div className="border-b border-slate-200 pb-4">
        <h3 className="text-xl font-bold text-slate-900 tracking-tight flex items-center gap-2">
          <FileText className="w-5 h-5 text-sky-600" />
          Cryptographic Audit Trail & Security Events
        </h3>
        <p className="text-xs text-slate-500 mt-1">
          Zero-knowledge tamper-evident event log. Passwords, secrets, and raw keys are never logged.
        </p>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-600 border-b border-slate-200 uppercase font-mono text-[11px] font-semibold">
              <tr>
                <th className="py-3.5 px-4">Timestamp</th>
                <th className="py-3.5 px-4">User (Role)</th>
                <th className="py-3.5 px-4">Security Action</th>
                <th className="py-3.5 px-4">Event Context</th>
                <th className="py-3.5 px-4">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 font-mono">
              {auditLogs.map((log) => (
                <tr key={log.id} className="hover:bg-slate-50 transition-colors">
                  <td className="py-3 px-4 text-slate-500 whitespace-nowrap">{log.timestamp}</td>
                  <td className="py-3 px-4 text-slate-800">
                    <span className="font-semibold">{log.user}</span>{' '}
                    <span className="text-[10px] text-sky-700">({log.role})</span>
                  </td>
                  <td className="py-3 px-4 text-sky-700 font-semibold">{log.action}</td>
                  <td className="py-3 px-4 text-slate-600 max-w-md truncate">{log.details}</td>
                  <td className="py-3 px-4">
                    <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      log.status === 'SUCCESS' ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' : 'bg-rose-50 text-rose-700 border border-rose-200'
                    }`}>
                      {log.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
