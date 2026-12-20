import { useEffect, useState } from 'react'
import type { SubmitEvent } from 'react'
import type { Session, SupabaseClient } from '@supabase/supabase-js'
import { profileError, syncMember, updateMember } from './accountApi'
import type { MemberProfile } from './accountApi'
import {Avatar} from "../ui/Avatar.tsx";
import {AppShell} from "../ui/AppShell.tsx";

const USERNAME = /^[a-z0-9_]{3,24}$/

function usernameHint(input: string, saved: string): { tone: 'ok' | 'info' | 'warn'; text: string } {
    const normalized = input.trim().toLowerCase()
    if (normalized === saved) return { tone: 'ok', text: `@${saved} is yours` }
    if (USERNAME.test(normalized)) return { tone: 'info', text: `Save to claim @${normalized}` }
    return { tone: 'warn', text: '3–24 letters, digits, or underscores' }
}

function ProfileEditor({ profile, token, onSaved }: {
    profile: MemberProfile
    token: string
    onSaved: (value: MemberProfile) => void
}) {
    const [username, setUsername] = useState(profile.username)
    const [displayName, setDisplayName] = useState(profile.displayName)
    const [avatarUrl, setAvatarUrl] = useState(profile.avatarUrl ?? '')
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [saved, setSaved] = useState(false)
    const hint = usernameHint(username, profile.username)

    async function save(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        if (busy) return
        const normalized = username.trim().toLowerCase()
        if (normalized !== profile.username && !USERNAME.test(normalized)) {
            setError('Choose 3–24 letters, digits, or underscores.')
            return
        }
        setBusy(true)
        setError('')
        setSaved(false)
        try {
            const updated = await updateMember(token, {
                username: normalized,
                displayName: displayName.trim(),
                avatarUrl: avatarUrl.trim() || null,
            })
            setUsername(updated.username)
            setDisplayName(updated.displayName)
            setAvatarUrl(updated.avatarUrl ?? '')
            setSaved(true)
            onSaved(updated)
        } catch (error) {
            setError(profileError(error))
        } finally {
            setBusy(false)
        }
    }

    return (
        <form onSubmit={save}>
            <div className="avatar-row">
                <Avatar name={profile.displayName} url={profile.avatarUrl} />
                <button type="button" className="btn btn-text" disabled={busy || !avatarUrl}
                        onClick={() => { setAvatarUrl(''); setSaved(false) }}>
                    Use default
                </button>
            </div>
            <div className="form-grid">
                <div className="field">
                    <label htmlFor="profile-name">Display name</label>
                    <input id="profile-name" autoComplete="nickname" required maxLength={80} value={displayName}
                           disabled={busy} onChange={(e) => { setDisplayName(e.target.value); setSaved(false) }} />
                </div>
                <div className="field">
                    <label htmlFor="profile-username">Username</label>
                    <input id="profile-username" autoComplete="username" value={username} maxLength={39}
                           required disabled={busy} aria-describedby="profile-username-hint"
                           onChange={(e) => { setUsername(e.target.value); setSaved(false) }} />
                    <p id="profile-username-hint" className={`field-hint ${hint.tone}`}>{hint.text}</p>
                </div>
                <div className="field span-2">
                    <label htmlFor="profile-avatar">Photo URL <span className="optional">(optional)</span></label>
                    <input id="profile-avatar" type="url" maxLength={2048} value={avatarUrl} disabled={busy}
                           placeholder="https://…" aria-describedby="profile-avatar-hint"
                           onChange={(e) => { setAvatarUrl(e.target.value); setSaved(false) }} />
                    <p id="profile-avatar-hint" className="field-hint">
                        Must start with https://. Leave blank to use your initial.
                    </p>
                </div>
            </div>
            {saved && <p className="notice" role="status">Profile saved.</p>}
            {error && <p className="notice notice-error" role="alert">{error}</p>}
            <div className="form-actions">
                <button type="submit" className="btn btn-primary" disabled={busy}>{busy ? 'Saving…' : 'Save profile'}</button>
            </div>
        </form>
    )
}

export function ProfileScreen({ session, client }: { session: Session; client: SupabaseClient }) {
    const [profile, setProfile] = useState<MemberProfile | null>(null)
    const [error, setError] = useState('')
    const [signOutError, setSignOutError] = useState('')
    const [signingOut, setSigningOut] = useState(false)
    const [retry, setRetry] = useState(0)
    const token = session.access_token
    const email = profile?.email ?? session.user.email ?? null

    useEffect(() => {
        const abort = new AbortController()
        syncMember(token, abort.signal).then(value => {
            if (!abort.signal.aborted) {
                setProfile(value)
                setError('')
            }
        }).catch((error: unknown) => {
            if (!abort.signal.aborted) setError(profileError(error))
        })
        return () => abort.abort()
    }, [token, retry])

    async function signOut() {
        if (signingOut) return
        setSigningOut(true)
        setSignOutError('')
        try {
            const { error } = await client.auth.signOut({ scope: 'local' })
            if (error) throw error
        } catch {
            setSignOutError('Could not sign out. Please try again.')
        } finally {
            setSigningOut(false)
        }
    }

    return (
        <AppShell displayName={profile?.displayName ?? null} avatarUrl={profile?.avatarUrl ?? null}>
            <h1 className="display page-title">Settings</h1>
            <div className="settings-grid">
                <nav className="settings-nav" aria-label="Settings sections">
                    <a href="#profile">Profile</a>
                    <a href="#account">Account</a>
                </nav>
                <div className="settings-sections">
                    <section id="profile" className="card" aria-labelledby="profile-heading">
                        <h2 id="profile-heading" className="card-title">Profile</h2>
                        {error ? <>
                            <p role="alert" className="notice notice-error">{error}</p>
                            <div className="form-actions">
                                <button className="btn btn-outline" onClick={() => setRetry(n => n + 1)}>Try again</button>
                            </div>
                        </> : profile
                            ? <ProfileEditor profile={profile} token={token} onSaved={setProfile} />
                            : <p role="status" className="muted">Connecting to your Lockroom account…</p>}
                    </section>

                    <section id="account" className="card" aria-labelledby="account-heading">
                        <h2 id="account-heading" className="card-title">Account</h2>
                        <div className="account-row">
                            <p>{email ? <>Signed in as <strong>{email}</strong></> : 'Signed in'}</p>
                            <button className="btn btn-outline btn-sm" onClick={() => void signOut()} disabled={signingOut}>
                                {signingOut ? 'Signing out…' : 'Sign out'}
                            </button>
                        </div>
                        {signOutError && <p className="notice notice-error" role="alert">{signOutError}</p>}
                    </section>
                </div>
            </div>
        </AppShell>
    )
}
