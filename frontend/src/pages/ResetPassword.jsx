import { useState, useEffect } from 'react'
import { useNavigate, useSearchParams, Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { Eye, EyeOff, KeyRound, FlaskConical, CheckCircle, XCircle } from 'lucide-react'
import { verifierTokenReset, confirmerResetPassword } from '../api/auth'
import ErrorMsg from '../components/ErrorMsg'

export default function ResetPassword() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')
  const navigate = useNavigate()

  const [tokenValide, setTokenValide] = useState(null) // null=chargement, true, false
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [error, setError] = useState(null)
  const [showNew, setShowNew] = useState(false)
  const [showConfirm, setShowConfirm] = useState(false)

  const { register, handleSubmit, watch } = useForm()

  useEffect(() => {
    if (!token) { setTokenValide(false); return }
    verifierTokenReset(token)
      .then(res => setTokenValide(res.data.valide))
      .catch(() => setTokenValide(false))
  }, [token])

  const onSubmit = async (data) => {
    if (data.nouveauMotDePasse !== data.confirm) {
      setError({ message: 'Les deux mots de passe ne correspondent pas.' })
      return
    }
    setError(null)
    setLoading(true)
    try {
      await confirmerResetPassword({ token, nouveauMotDePasse: data.nouveauMotDePasse })
      setSuccess(true)
      setTimeout(() => navigate('/login'), 3000)
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={styles.page}>
      <div style={styles.card}>
        <div style={styles.logoRow}>
          <div style={styles.logoIcon}><FlaskConical size={20} color="#fff" /></div>
          <div>
            <div style={styles.logoName}>Réactifs UASZ</div>
            <div style={styles.logoSub}>Laboratoire UFR-SS</div>
          </div>
        </div>

        {/* Chargement */}
        {tokenValide === null && (
          <p style={{ color: '#888', textAlign: 'center', fontSize: 14 }}>Vérification du lien...</p>
        )}

        {/* Token invalide ou expiré */}
        {tokenValide === false && (
          <div style={styles.errorBox}>
            <XCircle size={44} color="#e74c3c" />
            <h2 style={{ color: '#1a3c5e', margin: '12px 0 8px', fontSize: 18 }}>Lien invalide ou expiré</h2>
            <p style={{ color: '#888', fontSize: 13, lineHeight: 1.6, margin: '0 0 20px' }}>
              Ce lien de réinitialisation n'est plus valide. Il a peut-être déjà été utilisé ou a expiré (30 minutes).
            </p>
            <Link to="/mot-de-passe-oublie" style={styles.btn}>
              Demander un nouveau lien
            </Link>
          </div>
        )}

        {/* Formulaire */}
        {tokenValide === true && !success && (
          <>
            <div style={styles.iconCircle}><KeyRound size={26} color="#2563eb" /></div>
            <h2 style={styles.title}>Nouveau mot de passe</h2>
            <p style={styles.subtitle}>Choisissez un nouveau mot de passe sécurisé (minimum 6 caractères).</p>

            {error && <ErrorMsg error={error} />}

            <form onSubmit={handleSubmit(onSubmit)}>
              <div style={styles.field}>
                <label style={styles.label}>Nouveau mot de passe *</label>
                <div style={{ position: 'relative' }}>
                  <input style={styles.input} type={showNew ? 'text' : 'password'}
                    placeholder="Choisissez un mot de passe fort"
                    {...register('nouveauMotDePasse', { required: true, minLength: 6 })} />
                  <button type="button" style={styles.eyeBtn} onClick={() => setShowNew(v => !v)}>
                    {showNew ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
                  </button>
                </div>
              </div>
              <div style={styles.field}>
                <label style={styles.label}>Confirmer *</label>
                <div style={{ position: 'relative' }}>
                  <input style={styles.input} type={showConfirm ? 'text' : 'password'}
                    placeholder="Répétez le mot de passe"
                    {...register('confirm', { required: true })} />
                  <button type="button" style={styles.eyeBtn} onClick={() => setShowConfirm(v => !v)}>
                    {showConfirm ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
                  </button>
                </div>
              </div>
              <button style={styles.btn} type="submit" disabled={loading}>
                {loading ? 'Enregistrement...' : 'Enregistrer le nouveau mot de passe'}
              </button>
            </form>
          </>
        )}

        {/* Succès */}
        {success && (
          <div style={styles.successBox}>
            <CheckCircle size={48} color="#27ae60" />
            <h2 style={{ color: '#1a3c5e', margin: '12px 0 8px', fontSize: 18 }}>Mot de passe modifié !</h2>
            <p style={{ color: '#888', fontSize: 13, lineHeight: 1.6, margin: 0 }}>
              Votre mot de passe a été réinitialisé avec succès. Redirection vers la connexion...
            </p>
          </div>
        )}
      </div>
    </div>
  )
}

const styles = {
  page: { minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
    background: 'linear-gradient(135deg,#f0f4f8,#e8f0fe)', padding: 24 },
  card: { background: '#fff', borderRadius: 16, padding: '40px 44px', width: '100%', maxWidth: 440,
    boxShadow: '0 8px 32px rgba(0,0,0,0.1)', textAlign: 'center' },
  logoRow: { display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24, justifyContent: 'center' },
  logoIcon: { width: 38, height: 38, borderRadius: 10, background: 'linear-gradient(135deg,#2563eb,#1e40af)',
    display: 'flex', alignItems: 'center', justifyContent: 'center' },
  logoName: { fontSize: 14, fontWeight: 700, color: '#1a3c5e', textAlign: 'left' },
  logoSub: { fontSize: 11, color: '#888', textAlign: 'left' },
  iconCircle: { width: 56, height: 56, borderRadius: '50%', background: '#e8f0fe',
    display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 14px' },
  title: { fontSize: 20, fontWeight: 800, color: '#1a3c5e', margin: '0 0 8px' },
  subtitle: { fontSize: 13, color: '#888', lineHeight: 1.6, margin: '0 0 22px' },
  field: { marginBottom: 14, textAlign: 'left' },
  label: { display: 'block', fontSize: 12, fontWeight: 600, color: '#555', marginBottom: 5 },
  input: { width: '100%', padding: '12px 42px 12px 14px', border: '1.5px solid #e0e4ea',
    borderRadius: 10, fontSize: 14, boxSizing: 'border-box', outline: 'none' },
  eyeBtn: { position: 'absolute', right: 12, top: '50%', transform: 'translateY(-50%)',
    background: 'none', border: 'none', cursor: 'pointer', display: 'flex', alignItems: 'center' },
  btn: { display: 'block', width: '100%', padding: '13px', background: 'linear-gradient(135deg,#2563eb,#1e40af)',
    color: '#fff', border: 'none', borderRadius: 10, fontSize: 14, fontWeight: 700, cursor: 'pointer',
    textDecoration: 'none', boxShadow: '0 4px 14px rgba(37,99,235,0.35)', marginTop: 4 },
  errorBox: { display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4 },
  successBox: { display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 10 },
}
