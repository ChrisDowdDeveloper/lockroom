import { env } from '../config/env'
import { accountApiOrigin } from './authPolicy'

export type MemberProfile = {
    id: string
    email: string | null
    username: string
    displayName: string
    avatarUrl: string | null
    createdAt: string
    updatedAt: string
}

export type ProfileUpdate = {
    username: string
    displayName: string
    avatarUrl: string | null
}

export class AccountApiError extends Error {
    readonly status: number

    constructor(status: number) {
        super('Account request failed')
        this.status = status
    }
}

async function request(path: string, token: string, method: 'GET' | 'POST' | 'PUT',
                       body?: ProfileUpdate, signal?: AbortSignal): Promise<MemberProfile> {
    const base = accountApiOrigin(env.apiUrl)
    const response = await fetch(new URL(path, base), {
        method,
        mode: 'cors',
        credentials: 'omit',
        cache: 'no-store',
        redirect: 'error',
        headers: {
            Authorization: `Bearer ${token}`,
            ...(body ? { 'Content-Type': 'application/json' } : {}),
        },
        ...(body ? { body: JSON.stringify(body) } : {}),
        signal,
    })
    if (!response.ok) throw new AccountApiError(response.status)
    return await response.json() as MemberProfile
}

export function syncMember(token: string, signal?: AbortSignal) {
    return request('/api/accounts/sync', token, 'POST', undefined, signal)
}

export function getMember(token: string, signal?: AbortSignal) {
    return request('/api/accounts/me', token, 'GET', undefined, signal)
}

export function updateMember(token: string, profile: ProfileUpdate) {
    return request('/api/accounts/me', token, 'PUT', profile)
}

export function profileError(error: unknown): string {
    if (error instanceof AccountApiError) {
        if (error.status === 401) return 'Your session is no longer accepted. Sign out and sign in again.'
        if (error.status === 403) return 'Your Lockroom account is not available.'
        if (error.status === 409) return 'That username is already taken. Try another.'
        if (error.status === 400) return 'Check the username, display name, and avatar URL.'
    }
    return 'Lockroom is temporarily unavailable. Please try again.'
}
