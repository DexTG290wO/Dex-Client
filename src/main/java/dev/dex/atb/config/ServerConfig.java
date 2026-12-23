package dev.dex.atb.config;

/**
 * DonutSMP integration settings (Phase 6).
 *
 * SECURITY / COMPLIANCE GATE:
 *   {@link #enabled} defaults to FALSE and {@link #rulesConfirmed} defaults to FALSE.
 *   No server automation runs until Commander explicitly confirms the server's
 *   rules permit it AND enables the module. Every purchase additionally requires
 *   per-action confirmation (see MaterialConfig.requireConfirmation).
 *
 *   This module performs NO anti-cheat bypass, packet spoofing, exploit behaviour
 *   or detection evasion. It only sends normal chat/command strings the player
 *   could type by hand and reads command responses.
 */
public class ServerConfig {
    public boolean enabled = false;
    public String serverName = "DonutSMP";
    public String orderCommand = "/order";
    public String ahCommand = "/ah";
    public String checkpointHome = "ab_checkpoint";

    /** Cooldown between sent commands, in milliseconds (anti-spam / rate limit). */
    public int commandCooldownMs = 500;

    /** Bounded retries with cooldown before marking a command failed. */
    public int maxRetries = 3;

    /**
     * Must be set true by the user after confirming the target server's rules
     * allow this kind of automation. The module refuses to operate while false.
     */
    public boolean rulesConfirmed = false;

    /**
     * Verified DonutSMP order-command template. Blank means ordering is disabled.
     * Supported placeholders: {item}, {qty}. No order syntax is guessed by the mod.
     */
    public String orderTemplate = "";

    /**
     * Verified DonutSMP buy-command template. Blank means purchasing is disabled.
     * Supported placeholders: {item}, {qty}, {price}. No buy syntax is guessed by the mod.
     */
    public String buyTemplate = "";

    public ServerConfig() {
    }
}
