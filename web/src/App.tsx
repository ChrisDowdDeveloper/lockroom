import {useEffect, useState} from "react"
import type { Session, SupabaseClient } from '@supabase/supabase-js'
import { supabase } from './auth/supabase'
import { consumeMagicLink } from './auth/magicLink'
import { SignInScreen } from './auth/SignInScreen'
import { ConfirmScreen } from './auth/ConfirmScreen'
import { ProfileScreen } from './auth/ProfileScreen'
import './App.css'

// Run once per module load, outside React's StrictMode render/effect replay.
let initialLink = consumeMagicLink()

function AuthenticatedApp({ client }: { client: SupabaseClient }) {
  const [session, setSession] = useState<Session | null | undefined>(undefined)
  const [link, setLink] = useState(initialLink)

  useEffect(() => {
    let current = true
    const { data: { subscription } } = client.auth.onAuthStateChange((_event, next) => {
      if(current) setSession(next)
      // Never await or call another auth method inside this callback.
    })
    return () => {
      current = false
      subscription.unsubscribe()
    }
  }, [client])

  function finishLink() {
    initialLink = null
    globalThis.history.replaceState(null, '', '/')
    setLink(null)
  }

  if(link) return <ConfirmScreen client={client} link={link} onFinish={finishLink} />
  if(session === undefined) return <p className="muted" role="status">Restoring your session...</p>
  if(!session) return <SignInScreen client={client} />
  return <ProfileScreen key={session.user.id} session={session} client={client} />
}

export default function App() {
  return (
      <main className="auth-stage">
        <div className="auth-shell">
          <header className="brand">
            <div className="brand-mark" aria-hidden="true">L</div>
            <span>LOCKROOM</span>
          </header>
          <section className="auth-card" aria-label="Authentication">
            {supabase ? <AuthenticatedApp client={supabase} /> : <>
              <p className="eyebrow">DEVELOPMENT SETUP</p>
              <h1>Connect authentication.</h1>
              <p className="muted">Set the Supabase project URL and publishable key, then restart the web app.</p>
            </>}
          </section>
        </div>
      </main>
  )
}
