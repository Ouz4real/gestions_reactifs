import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { FlaskConical, Mail, ArrowLeft, CheckCircle } from 'lucide-react'
import { demanderResetPassword } from '../api/auth'
import ErrorMsg from '../components/ErrorMsg'

export default function MotDePasseOublie() {
  const { register, handleSubmit } = useForm()
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [error, setError] = useState(null)

  const onSubmit = async ({ email }) => {
    setError(null)
    setLoading(true)
    try {
      await demanderResetPassword(email)
      setSuccess(true)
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
          <div style={styles.logoIcon}><FlaskConical size={22} color="#fff" /></div>
          <div>
            <div style={styles.logoName}>Réactifs UASZ</div>
            <div style={styles.logoSub}>Laboratoire UFR-SS</div>
          </div>
        </div>

        {!success ? (
          <>
            <div style={styles.iconCircle}><Mail size={28} color="#2563eb" /></div>
            <h2 style={styles.title}>Mot de passe oublié ?</h2>
            <p style={styles.subtitle}>
              Saisissez votre adresse email. Si un compte existe, vous recevrez un lien de réinitialisation valable 30 minutes.
            </p>

            {error && <ErrorMsg error={error} />}

            <form onSubmit={handleSubmit(onSubmit)}>
              <div style={styles.field}>
                <label style={styles.label}>Email *</label>
                <input
                  style={styles.input}
                  type="email"
                  placeholder="votre.email@domaine.com"
                  {...register('email', { required: true })}
                />
              </div>
              <button style={styles.btn} type="submit" disabled={loading}>
                {loading ? 'Envoi en cours...' : 'Envoyer le lien de réinitialisation'}
              </button>
            </form>
          </>
        ) : (
          <div style={styles.successBox}>
            <CheckCircle size={48} color="#27ae60" />
            <h2 style={styles.successTitle}>Email envoyé !</h2>
            <p style={styles.successText}>
              Si un compte est associé à cet email, vous recevrez un lien de réinitialisation dans quelques minutes. Vérifiez aussi vos spams.
            </p>
          </div>
        )}

        <Link to="/login" style={styles.backLink}>
          <ArrowLeft size={14} /> Retour à la connexion
        </Link>
      </div>
    </div>
  )
}

const styles = {
  page: { minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
    background: 'linear-gradient(135deg, #f0f4f8, #e8f0fe)', padding: 24 },
  card: { background: '#fff', borderRadius: 16, padding: '40px 44px', width: '100%', maxWidth: 440,
    boxShadow: '0 8px 32px rgba(0,0,0,0.1)', textAlign: 'center' },
  logoRow: { display: 'flex', alignItems: 'center', gap: 12, marginBottom: 28, justifyContent: 'center' },
  logoIcon: { width: 40, height: 40, borderRadius: 10, background: 'linear-gradient(135deg,#2563eb,#1e40af)',
    display: 'flex', alignItems: 'center', justifyContent: 'center' },
  logoName: { fontSize: 14, fontWeight: 700, color: '#1a3c5e', textAlign: 'left' },
  logoSub: { fontSize: 11, color: '#888', textAlign: 'left' },
  iconCircle: { width: 60, height: 60, borderRadius: '50%', background: '#e8f0fe',
    display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 16px' },
  title: { fontSize: 20, fontWeight: 800, color: '#1a3c5e', margin: '0 0 10px' },
  subtitle: { fontSize: 13, color: '#888', lineHeight: 1.6, margin: '0 0 24px' },
  field: { marginBottom: 16, textAlign: 'left' },
  label: { display: 'block', fontSize: 12, fontWeight: 600, color: '#555', marginBottom: 6 },
  input: { width: '100%', padding: '12px 14px', border: '1.5px solid #e0e4ea',
    borderRadius: 10, fontSize: 14, boxSizing: 'border-box', outline: 'none' },
  btn: { width: '100%', padding: '13px', background: 'linear-gradient(135deg,#2563eb,#1e40af)',
    color: '#fff', border: 'none', borderRadius: 10, fontSize: 14, fontWeight: 700, cursor: 'pointer',
    boxShadow: '0 4px 14px rgba(37,99,235,0.35)' },
  successBox: { display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 12, padding: '16px 0' },
  successTitle: { fontSize: 20, fontWeight: 800, color: '#1a3c5e', margin: 0 },
  successText: { fontSize: 13, color: '#666', lineHeight: 1.6, margin: 0 },
  backLink: { display: 'inline-flex', alignItems: 'center', gap: 6, color: '#2563eb',
    fontSize: 13, textDecoration: 'none', marginTop: 20 },
}
