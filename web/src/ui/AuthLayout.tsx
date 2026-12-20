import type { ReactNode } from 'react'
import { Wordmark } from './Wordmark'

function Check() {
    return (
        <svg className="check" viewBox="0 0 20 20" fill="none" aria-hidden="true">
            <path d="M4 10.5l4 4 8-9" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
    )
}

/** Signed-out layout: brand panel on the left (desktop), form column on the right. */
export function AuthLayout({ children }: { children: ReactNode }) {
    return (
        <div className="auth-layout">
            <aside className="auth-hero">
                <Wordmark />
                <div className="auth-hero-copy">
                    <h2 className="auth-hero-title">Your group's NFL picks, all in one room.</h2>
                    <p className="auth-hero-lede">
                        Make weekly picks, lock your best one, compare odds across books and get two AI game reports a week.
                    </p>
                    <ul className="auth-hero-list">
                        <li><Check />Private groups with their own scoring</li>
                        <li><Check />Picks stay hidden until kickoff</li>
                        <li><Check />Head-to-head challenges for bragging rights</li>
                    </ul>
                </div>
                <p className="auth-hero-foot">Just for fun. Lockroom never takes real-money bets.</p>
            </aside>
            <main className="auth-main">
                <div className="auth-panel">
                    <Wordmark className="auth-mobile-brand" />
                    {children}
                    <p className="auth-mobile-foot">Just for fun: no real-money betting.</p>
                </div>
            </main>
        </div>
    )
}
