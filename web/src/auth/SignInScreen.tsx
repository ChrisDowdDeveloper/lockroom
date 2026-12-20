import { useState } from 'react'
import type { FormEvent } from 'react'
import type { SupabaseClient } from '@supabase/supabase-js'

export function SignInScreen({ client }: { client: SupabaseClient }) {
    const [email, setEmail] = useState('')
    const [sent, setSent] = useState(false)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [cooldownUntil, setCooldownUntil] = useState(0)

    async function send(event: FormEvent<HTMLFormElement>) {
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
            <p className="eyebrow">MEMBER ACCESS</p>
            <h1>{sent ? 'Check your inbox' : 'Welcome to Lockroom.'}</h1>
            <p className="muted">{sent
                ? 'If delivery is available for this address, you’ll receive a one-time sign-in link. Open it to continue.'
                : 'Enter your email to create an account or sign in. No password needed.'}</p>
            <form onSubmit={send}>
                <label htmlFor="email">Email address</label>
                <input id="email" type="email" autoComplete="email" required maxLength={254}
                       value={email} onChange={(event) => { setEmail(event.target.value); setSent(false) }}
                       placeholder="you@example.com" disabled={busy} />
                <button className="primary" type="submit" disabled={busy}>
                    {busy ? 'Sending…' : sent ? 'Send another link' : 'Send magic link'}
                </button>
            </form>
            {error && <p className="notice error" role="alert">{error}</p>}
            {sent && <p className="notice" role="status">Check spam or junk if the email doesn’t arrive.</p>}
        </>
    )
}
