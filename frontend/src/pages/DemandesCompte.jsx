import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState, useEffect } from 'react'
import { UserCheck, UserX, Clock, CheckCircle, XCircle, Calendar, Eye, X } from 'lucide-react'
import { getDemandesCompte, approuverDemandeCompte, rejeterDemandeCompte } from '../api/auth'
import Layout from '../components/Layout'
import Spinner from '../components/Spinner'
import ErrorMsg from '../components/ErrorMsg'

const ROLES = ['ROLE_TECHNICIEN', 'ROLE_MAJOR', 'ROLE_MAGASINIER', 'ROLE_ADMIN']
const ROLE_LABELS = {
  ROLE_TECHNICIEN: 'Technicien', ROLE_MAJOR: 'Major',
  ROLE_MAGASINIER: 'Magasinier', ROLE_ADMIN: 'Administrateur',
}

const STATUT_CONFIG = {
  EN_ATTENTE: { bg: '#fef3e2', color: '#e67e22', Icon: Clock,        label: 'En attente' },
  APPROUVEE:  { bg: '#eafaf1', color: '#27ae60', Icon: CheckCircle,  label: 'Approuvée' },
  REJETEE:    { bg: '#fdecea', color: '#e74c3c', Icon: XCircle,      label: 'Rejetée' },
}

function useIsMobile() {
  const [isMobile, setIsMobile] = useState(() => window.innerWidth < 768)
  useEffect(() => {
    const h = () => setIsMobile(window.innerWidth < 768)
    window.addEventListener('resize', h)
    return () => window.removeEventListener('resize', h)
  }, [])
  return isMobile
}

export default function DemandesCompte() {
  const qc = useQueryClient()
  const [error, setError] = useState(null)
  const [detail, setDetail] = useState(null)
  // rôles choisis par l'admin pour chaque demande (id → role)
  const [rolesChoisis, setRolesChoisis] = useState({})
  // commentaires de rejet
  const [commentaires, setCommentaires] = useState({})

  const { data: demandes = [], isLoading } = useQuery({
    queryKey: ['demandes-compte'],
    queryFn: () => getDemandesCompte().then(r => r.data),
  })

  const approuverMutation = useMutation({
    mutationFn: ({ id, roleChoisi }) => approuverDemandeCompte(id, roleChoisi),
    onSuccess: () => qc.invalidateQueries(['demandes-compte']),
    onError: setError,
  })

  const rejeterMutation = useMutation({
    mutationFn: ({ id, commentaire }) => rejeterDemandeCompte(id, commentaire),
    onSuccess: () => qc.invalidateQueries(['demandes-compte']),
    onError: setError,
  })

  const enAttente = demandes.filter(d => d.statut === 'EN_ATTENTE')
  const traitees  = demandes.filter(d => d.statut !== 'EN_ATTENTE')
  const isMobile  = useIsMobile()

  return (
    <Layout>
      <h2 style={styles.title}>Demandes de création de compte</h2>
      {error && <ErrorMsg error={error} />}

      {isLoading ? <Spinner /> : (
        <>
          {/* ── En attente ── */}
          {enAttente.length === 0 ? (
            <div style={styles.empty}>
              <CheckCircle size={40} color="#ccc" />
              <p>Aucune demande en attente</p>
            </div>
          ) : (
            <div style={styles.section}>
              <h3 style={styles.sectionTitle}>
                <Clock size={16} color="#e67e22" /> En attente ({enAttente.length})
              </h3>
              <div style={styles.cards}>
                {enAttente.map(d => (
                  <div key={d.id} style={styles.card}>
                    {/* Identité */}
                    <div style={styles.cardTop}>
                      <div style={styles.avatarWrap}>
                        <div style={styles.avatar}>{d.prenom?.[0]}{d.nom?.[0]}</div>
                        <div>
                          <div style={styles.name}>{d.prenom} {d.nom}</div>
                          <div style={styles.email}>{d.email}</div>
                        </div>
                      </div>
                      <div style={styles.meta}>
                        <Calendar size={12} /> {new Date(d.dateCreation).toLocaleDateString('fr-FR')}
                      </div>
                    </div>

                    {d.motif && <div style={styles.motif}>"{d.motif}"</div>}

                    {/* Sélecteur de rôle */}
                    <div style={styles.roleRow}>
                      <span style={styles.roleLabel}>Rôle :</span>
                      <select
                        style={styles.roleSelect}
                        value={rolesChoisis[d.id] ?? d.roledemande}
                        onChange={e => setRolesChoisis(prev => ({ ...prev, [d.id]: e.target.value }))}
                      >
                        {ROLES.map(r => (
                          <option key={r} value={r}>
                            {ROLE_LABELS[r]} {r === d.roledemande ? '(demandé)' : ''}
                          </option>
                        ))}
                      </select>
                    </div>

                    {/* Commentaire de rejet */}
                    <input
                      style={styles.commentaire}
                      placeholder="Commentaire de rejet (optionnel)"
                      value={commentaires[d.id] || ''}
                      onChange={e => setCommentaires(prev => ({ ...prev, [d.id]: e.target.value }))}
                    />

                    {/* Actions */}
                    <div style={styles.actions}>
                      <button style={styles.btnReject}
                        disabled={rejeterMutation.isPending}
                        onClick={() => rejeterMutation.mutate({ id: d.id, commentaire: commentaires[d.id] })}>
                        <UserX size={14} /> Rejeter
                      </button>
                      <button style={styles.btnApprove}
                        disabled={approuverMutation.isPending}
                        onClick={() => approuverMutation.mutate({
                          id: d.id,
                          roleChoisi: rolesChoisis[d.id] !== d.roledemande ? rolesChoisis[d.id] : undefined
                        })}>
                        <UserCheck size={14} /> Approuver
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* ── Historique ── */}
          {traitees.length > 0 && (
            <div style={styles.section}>
              <h3 style={styles.sectionTitle}>Historique</h3>
              {isMobile ? (
                <div>
                  {traitees.map(d => {
                    const cfg = STATUT_CONFIG[d.statut]
                    return (
                      <div key={d.id} style={styles.histCard}>
                        <div style={styles.histCardTop}>
                          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                            <div style={{ ...styles.avatar, width: 30, height: 30, fontSize: 11 }}>
                              {d.prenom?.[0]}{d.nom?.[0]}
                            </div>
                            <div>
                              <div style={{ fontSize: 14, fontWeight: 700, color: '#1a3c5e' }}>{d.prenom} {d.nom}</div>
                              <div style={{ fontSize: 11, color: '#888' }}>{d.email}</div>
                            </div>
                          </div>
                          <span style={{ ...styles.badge, background: cfg.bg, color: cfg.color }}>
                            <cfg.Icon size={11} /> {cfg.label}
                          </span>
                        </div>
                        <div style={styles.histRow}>
                          <span style={styles.histLabel}>Rôle demandé</span>
                          <span style={styles.histVal}>{ROLE_LABELS[d.roledemande]}</span>
                        </div>
                        <div style={styles.histRow}>
                          <span style={styles.histLabel}>Date</span>
                          <span style={styles.histVal}>{new Date(d.dateCreation).toLocaleDateString('fr-FR')}</span>
                        </div>
                        <button style={{ ...styles.btnDetail, marginTop: 10, width: '100%', justifyContent: 'center' }}
                          onClick={() => setDetail(d)}>
                          <Eye size={14} /> Voir détails
                        </button>
                      </div>
                    )
                  })}
                </div>
              ) : (
                <table style={styles.table}>
                  <thead>
                    <tr>
                      {['Utilisateur', 'Email', 'Rôle demandé', 'Statut', 'Date', 'Actions'].map(h => (
                        <th key={h} style={styles.th}>{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {traitees.map(d => {
                      const cfg = STATUT_CONFIG[d.statut]
                      return (
                        <tr key={d.id}>
                          <td style={styles.td}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                              <div style={{ ...styles.avatar, width: 28, height: 28, fontSize: 11 }}>
                                {d.prenom?.[0]}{d.nom?.[0]}
                              </div>
                              {d.prenom} {d.nom}
                            </div>
                          </td>
                          <td style={styles.td}>{d.email}</td>
                          <td style={styles.td}>{ROLE_LABELS[d.roledemande]}</td>
                          <td style={styles.td}>
                            <span style={{ ...styles.badge, background: cfg.bg, color: cfg.color }}>
                              <cfg.Icon size={11} /> {cfg.label}
                            </span>
                          </td>
                          <td style={styles.td}>{new Date(d.dateCreation).toLocaleDateString('fr-FR')}</td>
                          <td style={styles.td}>
                            <button style={styles.btnDetail} onClick={() => setDetail(d)}>
                              <Eye size={14} /> Voir détails
                            </button>
                          </td>
                        </tr>
                      )
                    })}
                  </tbody>
                </table>
              )}
            </div>
          )}
        </>
      )}

      {/* ── Modale détails ── */}
      {detail && (() => {
        const cfg = STATUT_CONFIG[detail.statut]
        return (
          <div style={styles.overlay} onClick={() => setDetail(null)}>
            <div style={styles.modal} onClick={e => e.stopPropagation()}>
              <div style={styles.modalHeader}>
                <h3 style={styles.modalTitle}>Détail de la demande</h3>
                <button style={styles.closeBtn} onClick={() => setDetail(null)}><X size={18} /></button>
              </div>
              <div style={{ ...styles.statutBanner, background: cfg.bg, color: cfg.color }}>
                <cfg.Icon size={16} /><span style={{ fontWeight: 700 }}>{cfg.label}</span>
              </div>
              <div style={styles.identite}>
                <div style={styles.bigAvatar}>{detail.prenom?.[0]}{detail.nom?.[0]}</div>
                <div>
                  <div style={styles.bigName}>{detail.prenom} {detail.nom}</div>
                  <div style={styles.bigEmail}>{detail.email}</div>
                </div>
              </div>
              <div style={styles.detailGrid}>
                <DR label="Rôle demandé"   value={ROLE_LABELS[detail.roledemande]} />
                <DR label="Motif"           value={detail.motif || '—'} />
                <DR label="Date de demande" value={new Date(detail.dateCreation).toLocaleString('fr-FR')} />
                {detail.commentaireRejet && (
                  <DR label="Motif de rejet" value={detail.commentaireRejet} color="#e74c3c" />
                )}
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 20 }}>
                <button style={styles.btnClose} onClick={() => setDetail(null)}>Fermer</button>
              </div>
            </div>
          </div>
        )
      })()}
    </Layout>
  )
}

function DR({ label, value, color }) {
  return (
    <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px 0', borderBottom: '1px solid #f0f2f5' }}>
      <span style={{ fontSize: 13, color: '#888' }}>{label}</span>
      <span style={{ fontSize: 14, color: color || '#1a3c5e', fontWeight: 600, maxWidth: '60%', textAlign: 'right' }}>{value}</span>
    </div>
  )
}

const styles = {
  title: { fontSize: 22, color: '#1a3c5e', marginBottom: 20 },
  section: { marginBottom: 28 },
  sectionTitle: { fontSize: 15, fontWeight: 700, color: '#1a3c5e', marginBottom: 16,
    display: 'flex', alignItems: 'center', gap: 8 },
  cards: { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 16 },
  card: { background: '#fff', borderRadius: 12, padding: 20, boxShadow: '0 2px 8px rgba(0,0,0,0.06)' },
  cardTop: { display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 10 },
  avatarWrap: { display: 'flex', alignItems: 'center', gap: 10 },
  avatar: { width: 36, height: 36, borderRadius: '50%', background: '#2563eb', color: '#fff',
    display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 13, fontWeight: 700, flexShrink: 0 },
  name: { fontSize: 14, fontWeight: 700, color: '#1a3c5e' },
  email: { fontSize: 12, color: '#888', marginTop: 2 },
  meta: { display: 'flex', alignItems: 'center', gap: 4, fontSize: 12, color: '#aaa' },
  motif: { fontSize: 13, color: '#666', fontStyle: 'italic', marginBottom: 12,
    background: '#f5f7fa', borderRadius: 8, padding: '8px 12px' },
  roleRow: { display: 'flex', alignItems: 'center', gap: 8, marginBottom: 10 },
  roleLabel: { fontSize: 12, fontWeight: 600, color: '#555', flexShrink: 0 },
  roleSelect: { flex: 1, padding: '6px 10px', border: '1.5px solid #e0e4ea',
    borderRadius: 8, fontSize: 13, background: '#fafbfc', outline: 'none' },
  commentaire: { width: '100%', padding: '8px 12px', border: '1.5px solid #e0e4ea',
    borderRadius: 8, fontSize: 13, marginBottom: 12, boxSizing: 'border-box', outline: 'none' },
  actions: { display: 'flex', gap: 8, justifyContent: 'flex-end' },
  btnApprove: { display: 'flex', alignItems: 'center', gap: 6, background: '#27ae60', color: '#fff',
    border: 'none', borderRadius: 8, padding: '8px 16px', cursor: 'pointer', fontWeight: 600, fontSize: 13 },
  btnReject: { display: 'flex', alignItems: 'center', gap: 6, background: '#fdecea', color: '#e74c3c',
    border: '1px solid #f5c6c6', borderRadius: 8, padding: '8px 16px', cursor: 'pointer', fontWeight: 600, fontSize: 13 },
  empty: { textAlign: 'center', color: '#aaa', padding: 48, background: '#fff', borderRadius: 12,
    display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 8 },
  table: { width: '100%', borderCollapse: 'collapse', background: '#fff', borderRadius: 12,
    boxShadow: '0 2px 8px rgba(0,0,0,0.06)', overflow: 'hidden' },
  th: { textAlign: 'left', padding: '10px 14px', background: '#f5f7fa', fontSize: 12, color: '#666', borderBottom: '2px solid #e8ecf0' },
  td: { padding: '11px 14px', fontSize: 14, borderBottom: '1px solid #f0f2f5' },
  badge: { borderRadius: 20, padding: '3px 10px', fontSize: 12, fontWeight: 600, display: 'inline-flex', alignItems: 'center', gap: 4 },
  btnDetail: { display: 'inline-flex', alignItems: 'center', gap: 6, background: '#e8f0fe',
    color: '#2563eb', border: 'none', borderRadius: 8, padding: '6px 12px', fontSize: 12, fontWeight: 600, cursor: 'pointer' },
  overlay: { position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.45)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 },
  modal: { background: '#fff', borderRadius: 14, padding: 28, width: 'min(460px, 95vw)', maxHeight: '90vh', overflowY: 'auto', boxShadow: '0 8px 40px rgba(0,0,0,0.18)' },
  modalHeader: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 },
  modalTitle: { fontSize: 17, color: '#1a3c5e', margin: 0, fontWeight: 700 },
  closeBtn: { background: 'none', border: 'none', cursor: 'pointer', color: '#888', padding: 4 },
  statutBanner: { display: 'flex', alignItems: 'center', gap: 8, borderRadius: 10, padding: '10px 16px', marginBottom: 16, fontWeight: 600, fontSize: 14 },
  identite: { display: 'flex', alignItems: 'center', gap: 14, marginBottom: 16, background: '#f5f7fa', borderRadius: 10, padding: '12px 14px' },
  bigAvatar: { width: 46, height: 46, borderRadius: '50%', background: '#2563eb', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 17, fontWeight: 700, flexShrink: 0 },
  bigName: { fontSize: 15, fontWeight: 700, color: '#1a3c5e' },
  bigEmail: { fontSize: 12, color: '#888', marginTop: 2 },
  detailGrid: { display: 'flex', flexDirection: 'column' },
  btnClose: { background: '#2563eb', color: '#fff', border: 'none', borderRadius: 8, padding: '9px 20px', cursor: 'pointer', fontWeight: 600, fontSize: 14 },
  histCard: { background: '#fff', borderRadius: 12, padding: '14px 16px', marginBottom: 10, boxShadow: '0 1px 4px rgba(0,0,0,0.07)', border: '1px solid #f0f2f5' },
  histCardTop: { display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 8, flexWrap: 'wrap', gap: 6 },
  histRow: { display: 'flex', justifyContent: 'space-between', padding: '5px 0', borderTop: '1px solid #f5f5f5' },
  histLabel: { fontSize: 12, color: '#888' },
  histVal: { fontSize: 13, fontWeight: 600, color: '#333' },
}
