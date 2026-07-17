import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { User, Eye, EyeOff, FlaskConical, Bell, ShieldCheck, ClipboardList, Users } from 'lucide-react'
import { login } from '../api/auth'
import { useAuth } from '../auth/AuthContext'
import ErrorMsg from '../components/ErrorMsg'

export default function Login() {
  const { register, handleSubmit } = useForm()
  const { loginUser } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  const onSubmit = async (data) => {
    setError(null)
    setLoading(true)
    try {
      const res = await login(data)
      const { token, ...userData } = res.data
      loginUser(userData, token)
      navigate('/dashboard')
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={styles.page}>
      {/* ── Colonne gauche : formulaire ── */}
      <div style={styles.left}>
        {/* Logo */}
        <div style={styles.logoRow}>
          <div style={styles.logoIcon}>
            <FlaskConical size={22} color="#fff" />
          </div>
          <div>
            <div style={styles.logoName}>Réactifs UASZ</div>
            <div style={styles.logoSub}>Laboratoire UFR-SS</div>
          </div>
        </div>

        {/* Titre */}
        <div style={styles.formHeader}>
          <h1 style={styles.formTitle}>Bon retour !</h1>
          <p style={styles.formSubtitle}>Veuillez saisir vos identifiants pour continuer</p>
        </div>

        {/* Formulaire */}
        {error && <ErrorMsg error={error} />}
        <form onSubmit={handleSubmit(onSubmit)} style={styles.form} autoComplete="off">
          <div style={styles.inputWrap}>
            <input
              style={styles.input}
              type="email"
              placeholder="Email *"
              autoComplete="username"
              {...register('email', { required: true })}
            />
            <User size={16} color="#aaa" style={styles.inputIcon} />
          </div>

          <div style={styles.inputWrap}>
            <input
              style={styles.input}
              type={showPassword ? 'text' : 'password'}
              placeholder="Mot de passe *"
              autoComplete="current-password"
              {...register('motDePasse', { required: true })}
            />
            <button
              type="button"
              style={styles.eyeBtn}
              onClick={() => setShowPassword(v => !v)}
            >
              {showPassword ? <EyeOff size={16} color="#aaa" /> : <Eye size={16} color="#aaa" />}
            </button>
          </div>

          {/* Se souvenir / Mot de passe oublié */}
          <div style={styles.rememberRow}>
            <label style={styles.rememberLabel}>
              <input type="checkbox" style={styles.checkbox} {...register('remember')} />
              Se souvenir de moi
            </label>
            <span style={styles.forgotLink} onClick={() => navigate('/mot-de-passe-oublie')}
              role="button" tabIndex={0}>
              Mot de passe oublié ?
            </span>
          </div>

          <button style={styles.submitBtn} type="submit" disabled={loading}>
            {loading ? 'Connexion en cours...' : 'Se connecter'}
          </button>
        </form>

        <p style={styles.footer}>
          Plateforme réservée au personnel autorisé du laboratoire de l'UFR des Sciences de la Santé de l'Univerité Assane Seck de Ziguinchor
        </p>
        <p style={styles.registerLink}>
          Vous n'avez pas de compte ?{' '}
          <Link to="/register" style={styles.link}>Créer un compte</Link>
        </p>
      </div>

      {/* ── Colonne droite : panneau bleu ── */}
      <div style={styles.right}>
        {/* Titre panneau */}
        <div style={styles.rightHeader}>
          <h2 style={styles.rightTitle}>Gestion Intelligente</h2>
          <p style={styles.rightSub}>Optimisez la gestion de vos réactifs et consommables</p>
        </div>

        {/* Illustration SVG laboratoire */}
        <div style={styles.illustration}>
          <svg viewBox="0 0 200 160" width="220" style={{ display: 'block' }}>
            {/* Paillasse */}
            <rect x="10" y="120" width="180" height="12" rx="4" fill="rgba(255,255,255,0.15)" />
            {/* Erlenmeyer */}
            <polygon points="80,60 70,118 110,118 100,60" fill="rgba(255,255,255,0.2)" stroke="rgba(255,255,255,0.5)" strokeWidth="1.5" />
            <rect x="85" y="52" width="30" height="10" rx="3" fill="rgba(255,255,255,0.25)" />
            {/* Liquide erlenmeyer */}
            <polygon points="73,100 107,100 110,118 70,118" fill="rgba(99,179,237,0.5)" />
            {/* Tube à essai 1 */}
            <rect x="125" y="70" width="14" height="48" rx="7" fill="rgba(255,255,255,0.2)" stroke="rgba(255,255,255,0.4)" strokeWidth="1.5" />
            <rect x="125" y="100" width="14" height="18" rx="6" fill="rgba(52,211,153,0.5)" />
            {/* Tube à essai 2 */}
            <rect x="148" y="78" width="14" height="40" rx="7" fill="rgba(255,255,255,0.2)" stroke="rgba(255,255,255,0.4)" strokeWidth="1.5" />
            <rect x="148" y="104" width="14" height="14" rx="6" fill="rgba(251,191,36,0.6)" />
            {/* Microscope simplifié */}
            <ellipse cx="45" cy="118" rx="18" ry="4" fill="rgba(255,255,255,0.2)" />
            <rect x="41" y="85" width="8" height="33" rx="3" fill="rgba(255,255,255,0.25)" />
            <ellipse cx="45" cy="84" rx="10" ry="5" fill="rgba(255,255,255,0.3)" />
            <line x1="45" y1="79" x2="55" y2="68" stroke="rgba(255,255,255,0.4)" strokeWidth="2" strokeLinecap="round" />
            <circle cx="57" cy="66" r="5" fill="rgba(255,255,255,0.2)" stroke="rgba(255,255,255,0.5)" strokeWidth="1.5" />
            {/* Bulles */}
            <circle cx="30" cy="50" r="6" fill="rgba(255,255,255,0.1)" />
            <circle cx="160" cy="40" r="9" fill="rgba(255,255,255,0.1)" />
            <circle cx="175" cy="65" r="5" fill="rgba(255,255,255,0.08)" />
          </svg>
        </div>

        {/* Features */}
        <div style={styles.features}>
          <Feature icon={Bell} text="Alertes stock faible et péremption en temps réel" />
          <Feature icon={ClipboardList} text="Traçabilité complète des mouvements FIFO" />
          <Feature icon={ShieldCheck} text="Accès sécurisé par rôle utilisateur" />
          <Feature icon={Users} text="Workflow de validation des demandes" />
        </div>
      </div>
    </div>
  )
}

function Feature({ icon: Icon, text }) {
  return (
    <div style={styles.featureItem}>
      <div style={styles.featureIcon}>
        <Icon size={16} color="#fff" />
      </div>
      <span style={styles.featureText}>{text}</span>
    </div>
  )
}

const styles = {
  page: {
    display: 'flex', minHeight: '100vh',
  },

  /* ── Gauche ── */
  left: {
    flex: '0 0 480px', width: 480,
    display: 'flex', flexDirection: 'column', justifyContent: 'center',
    padding: '48px 56px', background: '#fff',
  },
  logoRow: {
    display: 'flex', alignItems: 'center', gap: 12, marginBottom: 48,
  },
  logoIcon: {
    width: 44, height: 44, borderRadius: 12,
    background: 'linear-gradient(135deg, #2563eb, #1e40af)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    flexShrink: 0,
  },
  logoName: { fontSize: 15, fontWeight: 700, color: '#1a3c5e' },
  logoSub: { fontSize: 12, color: '#888', marginTop: 1 },
  formHeader: { marginBottom: 32 },
  formTitle: { fontSize: 28, fontWeight: 800, color: '#1a3c5e', margin: '0 0 8px' },
  formSubtitle: { fontSize: 14, color: '#888', margin: 0 },
  form: { display: 'flex', flexDirection: 'column', gap: 16 },
  inputWrap: { position: 'relative' },
  input: {
    width: '100%', padding: '14px 44px 14px 16px',
    border: '1.5px solid #e0e4ea', borderRadius: 10,
    fontSize: 14, color: '#333', background: '#fafbfc',
    boxSizing: 'border-box', outline: 'none',
    transition: 'border-color 0.15s',
  },
  inputIcon: {
    position: 'absolute', right: 14, top: '50%',
    transform: 'translateY(-50%)', pointerEvents: 'none',
  },
  eyeBtn: {
    position: 'absolute', right: 12, top: '50%',
    transform: 'translateY(-50%)', background: 'none',
    border: 'none', cursor: 'pointer', padding: 2,
    display: 'flex', alignItems: 'center',
  },
  rememberRow: {
    display: 'flex', justifyContent: 'space-between', alignItems: 'center',
    marginTop: 4,
  },
  rememberLabel: {
    display: 'flex', alignItems: 'center', gap: 8,
    fontSize: 13, color: '#555', cursor: 'pointer', userSelect: 'none',
  },
  checkbox: {
    width: 16, height: 16, accentColor: '#2563eb', cursor: 'pointer',
  },
  forgotLink: {
    fontSize: 13, color: '#2563eb', fontWeight: 600, cursor: 'pointer',
  },
  submitBtn: {
    marginTop: 8, padding: '14px',
    background: 'linear-gradient(135deg, #2563eb, #1e40af)',
    color: '#fff', border: 'none', borderRadius: 10,
    fontSize: 15, fontWeight: 700, cursor: 'pointer',
    boxShadow: '0 4px 14px rgba(37,99,235,0.4)',
    transition: 'opacity 0.15s',
  },
  footer: {
    marginTop: 20, fontSize: 12, color: '#bbb', textAlign: 'center', lineHeight: 1.5,
  },
  registerLink: {
    marginTop: 12, fontSize: 13, color: '#888', textAlign: 'center',
  },
  link: { color: '#2563eb', fontWeight: 600, textDecoration: 'none' },

  /* ── Droite ── */
  right: {
    flex: 1,
    background: 'linear-gradient(145deg, #1d4ed8 0%, #1e3a8a 50%, #1e2d6b 100%)',
    display: 'flex', flexDirection: 'column',
    alignItems: 'center', justifyContent: 'center',
    padding: '48px 40px',
  },
  rightHeader: { textAlign: 'center', marginBottom: 32 },
  rightTitle: { fontSize: 30, fontWeight: 800, color: '#fff', margin: '0 0 10px' },
  rightSub: { fontSize: 15, color: 'rgba(255,255,255,0.75)', margin: 0 },
  illustration: {
    marginBottom: 40,
    background: 'rgba(255,255,255,0.06)',
    borderRadius: 24, padding: 24,
  },
  features: { display: 'flex', flexDirection: 'column', gap: 14, width: '100%', maxWidth: 380 },
  featureItem: {
    display: 'flex', alignItems: 'center', gap: 14,
    background: 'rgba(255,255,255,0.1)',
    borderRadius: 12, padding: '14px 18px',
    backdropFilter: 'blur(4px)',
  },
  featureIcon: {
    width: 36, height: 36, borderRadius: 9,
    background: 'rgba(255,255,255,0.15)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    flexShrink: 0,
  },
  featureText: { fontSize: 13, color: 'rgba(255,255,255,0.9)', fontWeight: 500, lineHeight: 1.4 },
}
