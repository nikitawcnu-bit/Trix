// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

/**
 * Настройки Supabase.
 *
 * Реальные значения берутся в Supabase Dashboard:
 * Project Settings -> API -> Project URL и publishable/anon key.
 * Ключ service_role сюда добавлять нельзя: он даёт полный доступ к базе.
 */
object Config {
    const val SUPABASE_URL = "https://dfwjctakxzfvaxckybqv.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_zca-ClSsdHd0FV_Dv5Xq0g_m2pO7HFl"
}
