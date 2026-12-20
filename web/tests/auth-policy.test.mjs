import { test } from 'node:test'
import assert from 'node:assert/strict'
import { parseMagicLink, publicSupabaseOrigin, accountApiOrigin } from '../src/auth/authPolicy.ts'

test('accepts only the explicit confirmation callback and a single email hash', () => {
    assert.deepEqual(parseMagicLink('http://localhost:5173/auth/confirm?token_hash=abc123&type=email'), { tokenHash: 'abc123' })
    assert.equal(parseMagicLink('http://localhost:5173/?token_hash=abc123&type=email'), null)
    assert.deepEqual(parseMagicLink('http://localhost:5173/auth/confirm?type=email'), { tokenHash: null })
    assert.deepEqual(parseMagicLink('http://localhost:5173/auth/confirm?token_hash=abc&token_hash=def&type=email'), { tokenHash: null })
    assert.deepEqual(parseMagicLink('http://localhost:5173/auth/confirm?token_hash=abc&type=recovery'), { tokenHash: null })
    assert.deepEqual(parseMagicLink('http://localhost:5173/auth/confirm?token_hash=%3Cscript%3E&type=email'), { tokenHash: null })
})

test('accepts HTTPS project origin and publishable keys only', () => {
    assert.equal(publicSupabaseOrigin('https://project.supabase.co', 'sb_publishable_test'), 'https://project.supabase.co')
    assert.equal(publicSupabaseOrigin('http://project.supabase.co', 'sb_publishable_test'), null)
    assert.equal(publicSupabaseOrigin('https://project.supabase.co', 'sb_secret_test'), null)
    assert.equal(publicSupabaseOrigin('https://project.supabase.co/auth/v1', 'sb_publishable_test'), null)
    assert.equal(publicSupabaseOrigin('', ''), null)
})

test('bearer requests target only HTTPS or loopback HTTP origins', () => {
    assert.equal(accountApiOrigin('http://localhost:8080'), 'http://localhost:8080')
    assert.equal(accountApiOrigin('https://api.lockroom.example'), 'https://api.lockroom.example')
    assert.throws(() => accountApiOrigin('http://remote.example'))
    assert.throws(() => accountApiOrigin('https://user:secret@api.example'))
    assert.throws(() => accountApiOrigin('https://api.example/path?x=1'))
})
