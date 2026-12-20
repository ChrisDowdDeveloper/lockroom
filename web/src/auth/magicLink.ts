import { parseMagicLink } from './authPolicy'
import type { MagicLink } from './authPolicy'
export type { MagicLink } from './authPolicy'

/** Read only our explicit email callback. Strip bearer-like material before rendering. */
export function consumeMagicLink(): MagicLink | null {
    const link = parseMagicLink(window.location.href)
    if (link) window.history.replaceState(null, '', '/auth/confirm')
    return link
}
