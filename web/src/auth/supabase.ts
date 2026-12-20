import { createClient } from '@supabase/supabase-js'
import { env } from '../config/env'
import { publicSupabaseOrigin } from './authPolicy'

function configuredClient() {
    const origin = publicSupabaseOrigin(env.supabaseUrl, env.supabasePublishableKey)
    if (!origin) return null
    return createClient(origin, env.supabasePublishableKey, {
        auth: {
            flowType: 'pkce',
            // Our email template supplies an explicit one-use hash, not an implicit token URL.
            detectSessionInUrl: false,
            persistSession: true,
            autoRefreshToken: true,
        },
    })
}

export const supabase = configuredClient()
