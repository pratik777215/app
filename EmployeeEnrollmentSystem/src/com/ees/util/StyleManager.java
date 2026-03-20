package com.ees.util;
 
public class StyleManager {
 
    public static final String COLOR_PRIMARY    = "#0D1B2A";
    public static final String COLOR_SECONDARY  = "#1B3A4B";
    public static final String COLOR_ACCENT     = "#00BFA5";
    public static final String COLOR_ACCENT2    = "#FF6F61";
    public static final String COLOR_BG         = "#F0F4F8";
    public static final String COLOR_WHITE      = "#FFFFFF";
    public static final String COLOR_TEXT_DARK  = "#1A1A2E";
    public static final String COLOR_TEXT_GREY  = "#6B7280";
    public static final String COLOR_SUCCESS    = "#10B981";
    public static final String COLOR_WARNING    = "#F59E0B";
 
    public static String mainBg() {
        return "-fx-background-color: " + COLOR_BG + ";";
    }
 
    public static String sidebarBg() {
        return "-fx-background-color: " + COLOR_PRIMARY + "; -fx-pref-width: 220px;";
    }
 
    public static String primaryBtn() {
        return "-fx-background-color: " + COLOR_ACCENT + "; -fx-text-fill: white;" +
               "-fx-font-weight: bold; -fx-padding: 10 22; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 13px;";
    }
 
    public static String dangerBtn() {
        return "-fx-background-color: " + COLOR_ACCENT2 + "; -fx-text-fill: white;" +
               "-fx-font-weight: bold; -fx-padding: 10 22; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 13px;";
    }
 
    public static String outlineBtn() {
        return "-fx-background-color: transparent; -fx-text-fill: " + COLOR_ACCENT + ";" +
               "-fx-border-color: " + COLOR_ACCENT + "; -fx-border-radius: 6;" +
               "-fx-padding: 9 20; -fx-cursor: hand; -fx-font-size: 13px;";
    }
 
    public static String sidebarBtn() {
        return "-fx-background-color: transparent; -fx-text-fill: #CBD5E1;" +
               "-fx-alignment: center-left; -fx-font-size: 13px; -fx-padding: 10 16; -fx-cursor: hand;";
    }
 
    public static String sidebarBtnActive() {
        return "-fx-background-color: " + COLOR_ACCENT + "; -fx-text-fill: white;" +
               "-fx-alignment: center-left; -fx-font-size: 13px; -fx-padding: 10 16; -fx-background-radius: 6; -fx-cursor: hand;";
    }
 
    public static String card() {
        return "-fx-background-color: white; -fx-background-radius: 10;" +
               "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.07),12,0,0,4); -fx-padding: 20;";
    }
 
    public static String pageTitle() {
        return "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + COLOR_TEXT_DARK + ";";
    }
 
    public static String sectionLabel() {
        return "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + COLOR_ACCENT + "; -fx-padding: 6 0 2 0;";
    }
 
    public static String labelNormal() {
        return "-fx-font-size: 13px; -fx-text-fill: " + COLOR_TEXT_DARK + ";";
    }
 
    public static String inputField() {
        return "-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0;" +
               "-fx-border-radius: 6; -fx-background-radius: 6;" +
               "-fx-padding: 8 12; -fx-font-size: 13px; -fx-pref-width: 280;";
    }
 
    public static String statusBadge(String status) {
        String color;
        switch (status == null ? "" : status) {
            case "Verified":  color = COLOR_SUCCESS; break;
            case "Pending":   color = COLOR_WARNING; break;
            case "Rejected":  color = COLOR_ACCENT2; break;
            case "Inactive":  color = COLOR_TEXT_GREY; break;
            default:          color = COLOR_TEXT_GREY; break;
        }
        return "-fx-background-color: " + color + "; -fx-text-fill: white;" +
               "-fx-padding: 3 10; -fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;";
    }
}