import { useState } from 'react'

/** Shows the member's photo when one is set and loads, otherwise their initial. */
export function Avatar({ name, url, size = 'lg' }: {
    name: string | null | undefined
    url?: string | null
    size?: 'sm' | 'lg'
}) {
    const [failedUrl, setFailedUrl] = useState<string | null>(null)
    const initial = name?.trim().slice(0, 1).toUpperCase() || 'M'
    const showImage = Boolean(url) && url !== failedUrl

    return (
        <div className={`avatar avatar-${size}`} aria-hidden="true">
            {showImage
                ? <img src={url!} alt="" referrerPolicy="no-referrer" onError={() => setFailedUrl(url ?? null)} />
                : initial}
        </div>
    )
}
