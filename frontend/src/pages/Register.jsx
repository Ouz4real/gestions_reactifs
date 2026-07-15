import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { User, FlaskConical, CheckCircle } from 'lucide-react'
import { soumettreDemandeCompte } from '../api/auth'
import ErrorMsg from '../components/ErrorMsg'

const ROLES = [
  { value: 'ROLE_TECHNICIEN', label: 'Technicien de laboratoire' },
  { value: 'ROLE_MAJOR',      label: 'Major / Chef de service' },
  { value: 'ROLE_MAGASINIER', label: 'Magasinier / Chef des services généraux' },
]

export default function Register() {
  const { register, handleSubmit, formState: { errors } } = useForm()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [success, setSuccess] = useState(false)

  const onSubmit = async (data) => {
    setError(null)
    setLoading(true)
    try {
      await soumettreDemandeCompte({
        nom: data.nom,
        prenom: data.prenom,
        email: data.email,
        roledemande: data.roledemande,
        motif: data.motif,
      })
      setSuccess(true)
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }

  if (success) {
    return (
      <div style={styles.page}>
        <div style={styles.left}>
          <Logo />
          <div style={styles.successBox}>
            <div style={styles.successIcon}><CheckCircle size={52} color="#27ae60" /></div>
            <h2 style={styles.successTitle}>Demande envoyée !</h2>
            <p style={styles.successText}>
              Votre demande a bien été soumise. Une fois approuvée par l'administrateur,
              vous recevrez votre mot de passe temporaire par email.
            </p>
            <button style={styles.backBtn} onClick={() => navigate('/login')}>
              ← Retour à la connexion
            </button>
          </div>
        </div>
        <div style={styles.right}><RightPanel /></div>
      </div>
    )
  }

  return (
    <div style={styles.page}>
      <div style={styles.left}>
        <Logo />
        <div style={styles.formHeader}>
          <h1 style={styles.formTitle}>Créer un compte</h1>
          <p style={styles.formSubtitle}>
            Votre demande sera examinée par l'administrateur. Si elle est approuvée,
            vous recevrez vos identifiants par email.
          </p>
        </div>

        {error && <ErrorMsg error={error} />}

        <form onSubmit={handleSubmit(onSubmit)} style={styles.form}>
          <div style={styles.row}>
            <Field label="Nom *" error={errors.nom}>
              <input style={styles.input} placeholder="Votre nom"
                {...register('nom', { required: 'Obligatoire' })} />
            </Field>
            <Field label="Prénom *" error={errors.prenom}>
              <input style={styles.input} placeholder="Votre prénom"
                {...register('prenom', { required: 'Obligatoire' })} />
            </Field>
          </div>

          <Field label="Email *" error={errors.email}>
            <div style={{ position: 'relative' }}>
              <input style={styles.input} type="email" placeholder="votre.email@uasz.sn"
                {...register('email', { required: 'Obligatoire' })} />
              <User size={15} color="#aaa" style={{ position: 'absolute', right: 12, top: '50%', transform: 'translateY(-50%)' }} />
            </div>
          </Field>

          <Field label="Rôle souhaité *" error={errors.roledemande}>
            <select style={styles.input} {...register('roledemande', { required: 'Obligatoire' })}>
              <option value="">-- Sélectionner votre rôle --</option>
              {ROLES.map(r => <option key={r.value} value={r.value}>{r.label}</option>)}
            </select>
          </Field>

          <Field label="Motif de la demande *" error={errors.motif}>
            <textarea
              style={{ ...styles.input, height: 80, resize: 'vertical' }}
              placeholder="Expliquez pourquoi vous avez besoin d'un accès (ex: Nouvelle recrue service biochimie)"
              {...register('motif', { required: 'Obligatoire' })}
            />
          </Field>

          <button style={styles.submitBtn} type="submit" disabled={loading}>
            {loading ? 'Envoi en cours...' : 'Soumettre ma demande'}
          </button>
        </form>

        <p style={styles.loginLink}>
          Vous avez déjà un compte ?{' '}
          <Link to="/login" style={styles.link}>Se connecter</Link>
        </p>
      </div>
      <div style={styles.right}><RightPanel /></div>
    </div>
  )
}

function Logo() {
  return (
    <div style={styles.logoRow}>
      <div style={styles.logoIcon}><FlaskConical size={22} color="#fff" /></div>
      <div>
        <div style={styles.logoName}>Réactifs UASZ</div>
        <div style={styles.logoSub}>Laboratoire UFR-SS</div>
      </div>
    </div>
  )
}

function Field({ label, children, error }) {
  return (
    <div style={{ marginBottom: 14, flex: 1 }}>
      <label style={{ display: 'block', fontSize: 12, fontWeight: 600, color: '#555', marginBottom: 5 }}>{label}</label>
      {children}
      {error && <span style={{ color: '#e74c3c', fontSize: 11, marginTop: 3, display: 'block' }}>{error.message}</span>}
    </div>
  )
}

function RightPanel() {
  return (
    <>
      <div style={styles.rightHeader}>
        <h2 style={styles.rightTitle}>Comment ça fonctionne ?</h2>
        <p style={styles.rightSub}>Rejoignez la plateforme en 3 étapes</p>
      </div>
      <div style={styles.steps}>
        <Step num={1} color="#60a5fa" title="Soumettez votre demande"
          desc="Remplissez le formulaire avec vos informations et le motif de votre demande. Aucun mot de passe n'est requis." />
        <Step num={2} color="#34d399" title="Validation par l'admin"
          desc="L'administrateur examine votre demande. Il peut valider ou ajuster votre rôle." />
        <Step num={3} color="#f59e0b" title="Recevez vos accès par email"
          desc="Une fois approuvé, vous recevez un mot de passe temporaire par email. Changez-le dès votre première connexion." />
      </div>
      <div style={styles.infoBox}>
        <p style={styles.infoText}>
          ℹ️ Accès réservé au personnel du laboratoire de l'UFR des Sciences de la Santé de l'UASZ
        </p>
      </div>
    </>
  )
}

function Step({ num, color, title, desc }) {
  return (
    <div style={styles.stepItem}>
      <div style={{ ...styles.stepNum, background: color }}>{num}</div>
      <div>
        <div style={styles.stepTitle}>{title}</div>
        <div style={styles.stepDesc}>{desc}</div>
      </div>
    </div>
  )
}

const styles = {
  page: { display: 'flex', minHeight: '100vh' },
  left: { flex: '0 0 500px', width: 500, display: 'flex', flexDirection: 'column',
    justifyContent: 'center', padding: '40px 52px', background: '#fff', overflowY: 'auto' },
  logoRow: { display: 'flex', alignItems: 'center', gap: 12, marginBottom: 32 },
  logoIcon: { width: 44, height: 44, borderRadius: 12, flexShrink: 0,
    background: 'linear-gradient(135deg, #2563eb, #1e40af)',
    display: 'flex', alignItems: 'center', justifyContent: 'center' },
  logoName: { fontSize: 15, fontWeight: 700, color: '#1a3c5e' },
  logoSub: { fontSize: 12, color: '#888', marginTop: 1 },
  formHeader: { marginBottom: 24 },
  formTitle: { fontSize: 26, fontWeight: 800, color: '#1a3c5e', margin: '0 0 8px' },
  formSubtitle: { fontSize: 13, color: '#888', margin: 0, lineHeight: 1.6 },
  form: { display: 'flex', flexDirection: 'column', gap: 0 },
  row: { display: 'flex', gap: 12 },
  input: { width: '100%', padding: '11px 14px', border: '1.5px solid #e0e4ea',
    borderRadius: 10, fontSize: 14, color: '#333', background: '#fafbfc',
    boxSizing: 'border-box', outline: 'none' },
  submitBtn: { marginTop: 8, padding: '13px',
    background: 'linear-gradient(135deg, #2563eb, #1e40af)',
    color: '#fff', border: 'none', borderRadius: 10,
    fontSize: 15, fontWeight: 700, cursor: 'pointer',
    boxShadow: '0 4px 14px rgba(37,99,235,0.35)' },
  loginLink: { marginTop: 20, fontSize: 13, color: '#888', textAlign: 'center' },
  link: { color: '#2563eb', fontWeight: 600, textDecoration: 'none' },
  successBox: { textAlign: 'center', padding: '24px 0' },
  successIcon: { marginBottom: 16 },
  successTitle: { fontSize: 24, fontWeight: 800, color: '#1a3c5e', margin: '0 0 12px' },
  successText: { fontSize: 14, color: '#666', lineHeight: 1.7, marginBottom: 28 },
  backBtn: { background: '#2563eb', color: '#fff', border: 'none', borderRadius: 10,
    padding: '12px 24px', fontSize: 14, fontWeight: 600, cursor: 'pointer' },
  right: { flex: 1, background: 'linear-gradient(145deg, #1d4ed8, #1e3a8a, #1e2d6b)',
    display: 'flex', flexDirection: 'column', alignItems: 'center',
    justifyContent: 'center', padding: '48px 40px' },
  rightHeader: { textAlign: 'center', marginBottom: 32 },
  rightTitle: { fontSize: 26, fontWeight: 800, color: '#fff', margin: '0 0 8px' },
  rightSub: { fontSize: 14, color: 'rgba(255,255,255,0.75)', margin: 0 },
  steps: { display: 'flex', flexDirection: 'column', gap: 16, width: '100%', maxWidth: 380, marginBottom: 28 },
  stepItem: { display: 'flex', alignItems: 'flex-start', gap: 14,
    background: 'rgba(255,255,255,0.1)', borderRadius: 14, padding: '14px 18px' },
  stepNum: { width: 34, height: 34, borderRadius: '50%', flexShrink: 0,
    display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 15, fontWeight: 800, color: '#fff' },
  stepTitle: { fontSize: 14, fontWeight: 700, color: '#fff', marginBottom: 4 },
  stepDesc: { fontSize: 12, color: 'rgba(255,255,255,0.75)', lineHeight: 1.5 },
  infoBox: { background: 'rgba(255,255,255,0.08)', borderRadius: 12,
    padding: '12px 18px', maxWidth: 380, width: '100%' },
  infoText: { fontSize: 12, color: 'rgba(255,255,255,0.8)', margin: 0 },
}
