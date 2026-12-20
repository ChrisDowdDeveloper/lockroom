import { useState } from 'react'
import type { SubmitEvent } from 'react'
import type { SupabaseClient } from '@supabase/supabase-js'

export function SignInScreen({ client }: { client: SupabaseClient }) {
    const [email, setEmail] = useState('')
    const [sent, setSent] = useState(false)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [cooldownUntil, setCooldownUntil] = useState(0)

    async function send(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        if (busy) return
        if (Date.now() < cooldownUntil) {
            setError('Please wait at least a minute before requesting another link.')
            return
        }
        setBusy(true)
        setError('')
        setCooldownUntil(Date.now() + 60_000)
        try {
            const { error: authError } = await client.auth.signInWithOtp({
                email: email.trim(),
                options: {
                    shouldCreateUser: true,
                    emailRedirectTo: new URL('/auth/confirm', window.location.origin).href,
                },
            })
            if (authError) throw authError
            setSent(true)
        } catch {
            setError('Unable to send a link. Check the address and try again in a minute.')
        } finally {
            setBusy(false)
        }
    }

    return (
        <>
            <h1 className="display">{sent ? 'Check your inbox' : 'Sign in'}</h1>
            <p className="lede">{sent
                ? <>We sent a sign-in link to <strong>{email.trim()}</strong>. Open it to finish signing in.</>
                : 'Enter your email and we’ll send you a one-time sign-in link. New to Lockroom? The same link creates your account.'}</p>
            <form className="stack" onSubmit={send}>
                <div className="field">
                    <label htmlFor="email">Email</label>
                    <input id="email" type="email" autoComplete="email" required maxLength={254}
                           value={email} onChange={(event) => { setEmail(event.target.value); setSent(false) }}
                           placeholder="you@example.com" disabled={busy} />
                </div>
                <button className="btn btn-primary btn-block" type="submit" disabled={busy}>
                    {busy ? 'Sending…' : sent ? 'Send another link' : 'Email me a sign-in link'}
                </button>
            </form>
            {error && <p className="notice notice-error" role="alert">{error}</p>}
            {sent && <p className="notice" role="status">Didn’t get it? Check spam or junk, or send another link after a minute.</p>}
            <p className="fine-print">No password needed. Each link works once and expires soon.</p>
        </>
    )
}
