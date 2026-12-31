package org.firstinspires.ftc.teamcode.core

enum class RobotHardware(val deviceName: String) {
    M_WHEEL_FR("frontRight"),
    M_WHEEL_BR("backRight"),
    M_WHEEL_FL("frontLeft"),
    M_WHEEL_BL("backLeft"),
    M_SHOOTER("shooter"),
    M_TRANSFER("transfer"),
    M_INTAKE("intake"),

    S_TURRET("turret"),
    S_TURRET_1("turret1"),
    S_TURRET_2("turret2"),
    S_HOOD_1("hood1"),
    S_GATE("gate"),
    S_RAMP("ramp"),

    I2C_OCTOQUAD("octoquad"),

    CAM_TURRET("arducam"),
    CAM_LL("limelight"),

    Q_TRANSFER("backRight"),
    Q_TURRET("frontRight"),

    A_TURRET("turretAnalog"),

    PWM_LED_1("led1")
}