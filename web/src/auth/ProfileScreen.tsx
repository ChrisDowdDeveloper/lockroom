import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import type { Session, SupabaseClient } from '@supabase/supabase-js'
import { profileError, syncMember, updateMember } from './accountApi'
import type { MemberProfile } from './accountApi'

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

    async function save(event: FormEvent<HTMLFormElement>) {
        event.preventDefault()
        if (busy) return
        const normalized = username.trim().toLowerCase()
        if (normalized !== profile.username && !/^[a-z0-9_]{3,24}$/.test(normalized)) {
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
            <label htmlFor="profile-username">Username</label>
            <input id="profile-username" autoComplete="username" value={username} maxLength={39}
                   required disabled={busy} onChange={(e) => { setUsername(e.target.value); setSaved(false) }} />
            <p className="field-help">Custom usernames use 3–24 letters, digits, or underscores. Your temporary username can stay unchanged.</p>
            <label htmlFor="profile-name">Display name</label>
            <input id="profile-name" autoComplete="nickname" required maxLength={80} value={displayName}
                   disabled={busy} onChange={(e) => { setDisplayName(e.target.value); setSaved(false) }} />
            <label htmlFor="profile-avatar">Avatar URL <span className="field-help">(optional)</span></label>
            <input id="profile-avatar" type="url" maxLength={2048} value={avatarUrl}
                   disabled={busy} placeholder="https://…" onChange={(e) => { setAvatarUrl(e.target.value); setSaved(false) }} />
            <p className="field-help">Leave blank for your default avatar. Lockroom does not retrieve the image server-side.</p>
            <button type="submit" className="primary" disabled={busy}>{busy ? 'Saving…' : 'Save profile'}</button>
            {saved && <p className="notice" role="status">Profile saved.</p>}
            {error && <p className="notice error" role="alert">{error}</p>}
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
        <>
            <p className="eyebrow">YOUR ACCOUNT</p>
            <h1>{profile && !error ? 'Your profile.' : 'Member access.'}</h1>
            {error ? <>
                <p role="alert" className="notice error">{error}</p>
                <button className="secondary" onClick={() => setRetry(n => n + 1)}>Retry</button>
            </> : profile ? <>
                <div className="profile-summary">
                    <div className="avatar" aria-hidden="true">{profile.displayName.slice(0, 1).toUpperCase() || 'M'}</div>
                    <div><strong>{profile.displayName}</strong><p className="muted">{profile.email ?? 'No email on file'}</p></div>
                </div>
                <ProfileEditor profile={profile} token={token} onSaved={setProfile} />
            </> : <p role="status" className="muted">Connecting to your Lockroom account…</p>}
            <button className="secondary" onClick={() => void signOut()} disabled={signingOut}>
                {signingOut ? 'Signing out…' : 'Sign out'}
            </button>
            {signOutError && <p className="notice error" role="alert">{signOutError}</p>}
        </>
    )
}
