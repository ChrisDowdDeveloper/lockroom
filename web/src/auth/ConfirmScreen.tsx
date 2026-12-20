import { useState } from 'react'
import type { SupabaseClient } from '@supabase/supabase-js'
import type { MagicLink } from './magicLink'

export function ConfirmScreen({ client, link, onFinish }: {
    client: SupabaseClient
    link: MagicLink
    onFinish: () => void
}) {
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [attempted, setAttempted] = useState(false)

    async function confirm() {
        if (!link.tokenHash || busy || attempted) return
        setBusy(true)
        setAttempted(true)
        try {
            const { data, error: authError } = await client.auth.verifyOtp({
                token_hash: link.tokenHash,
                type: 'email',
            })
            if (authError || !data.session) throw new Error('Invalid or expired link')
            onFinish()
        } catch {
            setError('This link could not be used. Request a new link to continue.')
        } finally {
            setBusy(false)
        }
    }

    return (
        <>
            <p className="eyebrow">EMAIL VERIFICATION</p>
            <h1>Confirm sign-in.</h1>
            <p className="muted">Continue only if you requested this link yourself. Signing in may replace a session in this browser.</p>
            {!link.tokenHash && <p className="notice error" role="alert">This link is missing, invalid, or already cleared.</p>}
            {error && <p className="notice error" role="alert">{error}</p>}
            <button className="primary" onClick={() => void confirm()} disabled={!link.tokenHash || busy || attempted}>
                {busy ? 'Confirming…' : 'Confirm sign-in'}
            </button>
            <button className="secondary" onClick={onFinish} disabled={busy}>Back to Lockroom</button>
        </>
    )
}
