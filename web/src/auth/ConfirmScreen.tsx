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
            <h1 className="display">Confirm sign-in</h1>
            <p className="lede">Tap the button below to finish signing in. Only continue if you asked for this link.</p>
            <div className="stack">
                <button className="btn btn-primary btn-block" onClick={() => void confirm()}
                        disabled={!link.tokenHash || busy || attempted}>
                    {busy ? 'Confirming…' : 'Confirm sign-in'}
                </button>
                <button className="btn btn-outline btn-block" onClick={onFinish} disabled={busy}>Back to Lockroom</button>
            </div>
            {!link.tokenHash && <p className="notice notice-error" role="alert">This link is incomplete or invalid. Request a new sign-in link.</p>}
            {error && <p className="notice notice-error" role="alert">{error}</p>}
            <p className="fine-print">Signing in replaces any account that’s already signed in on this browser.</p>
        </>
    )
}
