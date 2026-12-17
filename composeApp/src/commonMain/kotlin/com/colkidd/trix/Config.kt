// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

/**
 * Настройки Supabase.
 *
 * Реальные значения берутся в Supabase Dashboard:
 * Project Settings -> API -> Project URL и anon public key.
 * Ключ service_role сюда добавлять нельзя: он даёт полный доступ к базе.
 */
object Config {
    const val SUPABASE_URL = "MY_SUPABASE_URL"
    const val SUPABASE_ANON_KEY = "MY_SUPABASE_ANON_KEY"
}
