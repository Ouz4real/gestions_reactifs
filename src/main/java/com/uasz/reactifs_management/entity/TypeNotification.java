package com.uasz.reactifs_management.entity;

public enum TypeNotification {
    DEMANDE,       // nouvelle demande de réactif
    VALIDATION,    // demande validée ou rejetée
    DISTRIBUTION,  // stock distribué
    LOT,           // nouveau lot réceptionné
    STOCK,         // alerte stock faible
    COMPTE,        // demande de compte
    SYSTEME        // notifications système
}
