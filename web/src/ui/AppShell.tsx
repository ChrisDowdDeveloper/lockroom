import type { ReactNode } from 'react'
import { Avatar } from './Avatar'
import { Wordmark } from './Wordmark'

/** Signed-in layout: sidebar on desktop, top bar on tablet and phone. */
export function AppShell({ displayName, avatarUrl, children }: {
    displayName: string | null
    avatarUrl: string | null
    children: ReactNode
}) {
    return (
        <div className="app-layout">
            <aside className="app-sidebar">
                <Wordmark />
                <div className="user-chip">
                    <Avatar name={displayName} url={avatarUrl} size="sm" />
                    <div>
                        <strong>{displayName ?? 'Member'}</strong>
                        <span>Settings</span>
                    </div>
                </div>
            </aside>
            <header className="app-topbar">
                <Wordmark />
            </header>
            <main className="app-main">{children}</main>
        </div>
    )
}
