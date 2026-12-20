export type MagicLink = { tokenHash: string | null }

export function parseMagicLink(href: string): MagicLink | null {
    const url = new URL(href)
    if (url.pathname !== '/auth/confirm') return null
    const hash = url.searchParams.get('token_hash')
    const valid = url.searchParams.getAll('type').length === 1 &&
        url.searchParams.getAll('token_hash').length === 1 &&
        url.searchParams.get('type') === 'email' && hash &&
        hash.length <= 512 && /^[A-Za-z0-9_-]+$/.test(hash)
    return { tokenHash: valid ? hash : null }
}

export function publicSupabaseOrigin(rawUrl: string, key: string): string | null {
    try {
        const url = new URL(rawUrl)
        if (url.protocol !== 'https:' || url.username || url.password ||
            url.search || url.hash || url.pathname !== '/' ||
            !key.startsWith('sb_publishable_') || key.length <= 'sb_publishable_'.length) return null
        return url.origin
    } catch {
        return null
    }
}

export function accountApiOrigin(rawUrl: string): string {
    const url = new URL(rawUrl)
    const loopback = url.hostname === 'localhost' || url.hostname === '127.0.0.1'
    if (url.username || url.password || url.search || url.hash || url.pathname !== '/' ||
        (url.protocol !== 'https:' && !(loopback && url.protocol === 'http:'))) {
        throw new Error('Invalid API configuration')
    }
    return url.origin
}
