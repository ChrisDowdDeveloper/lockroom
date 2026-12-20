import { useEffect, useState } from 'react'
import type { Session, SupabaseClient } from '@supabase/supabase-js'
import '@fontsource/barlow-condensed/700.css'
import '@fontsource-variable/inter/index.css'
import { supabase } from './auth/supabase'
import { consumeMagicLink } from './auth/magicLink'
import { SignInScreen } from './auth/SignInScreen'
import { ConfirmScreen } from './auth/ConfirmScreen'
import { ProfileScreen } from './auth/ProfileScreen'
import { AuthLayout } from './ui/AuthLayout'
import './App.css'

// Run once per module load, outside React's StrictMode render/effect replay.
let initialLink = consumeMagicLink()

function AuthenticatedApp({ client }: { client: SupabaseClient }) {
  const [session, setSession] = useState<Session | null | undefined>(undefined)
  const [link, setLink] = useState(initialLink)

  useEffect(() => {
    let current = true
    const { data: { subscription } } = client.auth.onAuthStateChange((_event, next) => {
      if (current) setSession(next)
      // Never await or call another auth method inside this callback.
    })
    return () => {
      current = false
      subscription.unsubscribe()
    }
  }, [client])

  function finishLink() {
    initialLink = null
    window.history.replaceState(null, '', '/')
    setLink(null)
  }

  if (link) return <AuthLayout><ConfirmScreen client={client} link={link} onFinish={finishLink} /></AuthLayout>
  if (session === undefined) return <AuthLayout><p className="lede" role="status">Restoring your session…</p></AuthLayout>
  if (!session) return <AuthLayout><SignInScreen client={client} /></AuthLayout>
  return <ProfileScreen key={session.user.id} session={session} client={client} />
}

export default function App() {
  if (supabase) return <AuthenticatedApp client={supabase} />
  return (
      <AuthLayout>
        <h1 className="display">Connect authentication</h1>
        <p className="lede">Set the Supabase project URL and publishable key, then restart the web app.</p>
      </AuthLayout>
  )
}
