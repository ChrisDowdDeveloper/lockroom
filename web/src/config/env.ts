export const env = Object.freeze({
    apiUrl:
        import.meta.env.VITE_API_URL ||
        "http://localhost:8080",

    supabaseUrl:
        import.meta.env.VITE_SUPABASE_URL || "",

    supabasePublishableKey:
        import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY || "",

    isDevelopment: import.meta.env.DEV,

    isProduction: import.meta.env.PROD,
});