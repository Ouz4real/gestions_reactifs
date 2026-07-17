import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { Eye, EyeOff, KeyRound, ShieldCheck } from 'lucide-react'
import { changerMotDePasse } from '../api/auth'
import { useAuth } from '../auth/AuthContext'
import ErrorMsg from '../components/ErrorMsg'

export default function ChangerMotDePasse() {
  const { user, loginUser } = useAuth()
  const navigate = useNavigate()
  const { register, handleSubmit, watch } = useForm()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [showOld, setShowOld] = useState(false)
  const [showNew, setShowNew] = useState(false)
  const [showConfirm, setShowConfirm] = useState(false)

  const onSubmit = async (data) => {
    if (data.nouveauMotDePasse !== data.confirm) {
      setError({ message: 'Les deux nouveaux mots de passe ne correspondent pas.' })
      return
    }
    setError(null)
    setLoading(true)
    try {
      await changerMotDePasse({
        ancienMotDePasse: data.ancienMotDePasse,
        nouveauMotDePasse: data.nouveauMotDePasse,
      })
      // Mettre à jour le contexte : premierConnexion = false
      const token = localStorage.getItem('token')
      loginUser({ ...user, premierConnexion: false }, token)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={styles.page}>
      <div style={styles.card}>
        {/* Icône */}
        <div style={styles.iconWrap}>
          <KeyRound size={32} color="#2563eb" />
        </div>

        {/* Titre */}
        <h1 style={styles.title}>Changement de mot de passe obligatoire</h1>
        <p style={styles.subtitle}>
          Bonjour <strong>{user?.prenom}</strong>, vous utilisez un mot de passe temporaire.<br />
          Veuillez définir un nouveau mot de passe pour accéder à la plateforme.
        </p>

        {error && <ErrorMsg error={error} />}

        <form onSubmit={handleSubmit(onSubmit)}>
          {/* Mot de passe temporaire */}
          <div style={styles.field}>
            <label style={styles.label}>Mot de passe temporaire reçu par email *</label>
            <div style={styles.inputWrap}>
              <input
                style={styles.input}
                type={showOld ? 'text' : 'password'}
                placeholder="Saisissez le mot de passe reçu par email"
                {...register('ancienMotDePasse', { required: true })}
              />
              <button type="button" style={styles.eyeBtn} onClick={() => setShowOld(v => !v)}>
                {showOld ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
              </button>
            </div>
          </div>

          {/* Nouveau mot de passe */}
          <div style={styles.field}>
            <label style={styles.label}>Nouveau mot de passe * (6 caractères minimum)</label>
            <div style={styles.inputWrap}>
              <input
                style={styles.input}
                type={showNew ? 'text' : 'password'}
                placeholder="Choisissez un mot de passe sécurisé"
                {...register('nouveauMotDePasse', { required: true, minLength: 6 })}
              />
              <button type="button" style={styles.eyeBtn} onClick={() => setShowNew(v => !v)}>
                {showNew ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
              </button>
            </div>
          </div>

          {/* Confirmation */}
          <div style={styles.field}>
            <label style={styles.label}>Confirmer le nouveau mot de passe *</label>
            <div style={styles.inputWrap}>
              <input
                style={styles.input}
                type={showConfirm ? 'text' : 'password'}
                placeholder="Répétez le nouveau mot de passe"
                {...register('confirm', { required: true })}
              />
              <button type="button" style={styles.eyeBtn} onClick={() => setShowConfirm(v => !v)}>
                {showConfirm ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
              </button>
            </div>
          </div>

          {/* Info */}
          <div style={styles.infoBox}>
            <ShieldCheck size={14} color="#2563eb" />
            <span style={styles.infoText}>
              Choisissez un mot de passe fort : mélangez lettres, chiffres et caractères spéciaux.
            </span>
          </div>

          <button style={styles.submitBtn} type="submit" disabled={loading}>
            {loading ? 'Enregistrement...' : 'Enregistrer mon mot de passe'}
          </button>
        </form>
      </div>
    </div>
  )
}

const styles = {
  page: {
    minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
    background: 'linear-gradient(135deg, #f0f4f8 0%, #e8f0fe 100%)', padding: 24,
  },
  card: {
    background: '#fff', borderRadius: 16, padding: '40px 44px', width: '100%', maxWidth: 500,
    boxShadow: '0 8px 32px rgba(0,0,0,0.1)',
  },
  iconWrap: {
    width: 64, height: 64, borderRadius: '50%', background: '#e8f0fe',
    display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 20px',
  },
  title: { fontSize: 22, fontWeight: 800, color: '#1a3c5e', textAlign: 'center', margin: '0 0 10px' },
  subtitle: { fontSize: 14, color: '#666', textAlign: 'center', lineHeight: 1.6, margin: '0 0 28px' },
  field: { marginBottom: 18 },
  label: { display: 'block', fontSize: 12, fontWeight: 600, color: '#555', marginBottom: 6 },
  inputWrap: { position: 'relative' },
  input: {
    width: '100%', padding: '12px 42px 12px 14px', border: '1.5px solid #e0e4ea',
    borderRadius: 10, fontSize: 14, color: '#333', background: '#fafbfc',
    boxSizing: 'border-box', outline: 'none',
  },
  eyeBtn: {
    position: 'absolute', right: 12, top: '50%', transform: 'translateY(-50%)',
    background: 'none', border: 'none', cursor: 'pointer', padding: 2,
    display: 'flex', alignItems: 'center',
  },
  infoBox: {
    display: 'flex', alignItems: 'center', gap: 8,
    background: '#e8f0fe', borderRadius: 8, padding: '10px 14px', marginBottom: 20,
  },
  infoText: { fontSize: 12, color: '#2563eb', lineHeight: 1.4 },
  submitBtn: {
    width: '100%', padding: '14px',
    background: 'linear-gradient(135deg, #2563eb, #1e40af)',
    color: '#fff', border: 'none', borderRadius: 10,
    fontSize: 15, fontWeight: 700, cursor: 'pointer',
    boxShadow: '0 4px 14px rgba(37,99,235,0.35)',
  },
}
