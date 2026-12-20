export function Wordmark({ className = '' }: { className?: string }) {
    return (
        <p className={`wordmark ${className}`.trim()}>
            <span aria-hidden="true">LOCK<span className="wordmark-accent">ROOM</span></span>
            <span className="sr-only">Lockroom</span>
        </p>
    )
}
