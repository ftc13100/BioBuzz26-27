package org.firstinspires.ftc.teamcode.core

enum class RobotHardware(val deviceName: String) {
    M_WHEEL_FR("frontRight"),
    M_WHEEL_BR("backRight"),
    M_WHEEL_FL("frontLeft"),
    M_WHEEL_BL("backLeft"),
    M_SHOOTER("shooter"),
    M_TRANSFER("transfer"),
    M_INTAKE("intake"),

    S_TURRET_1("turret1"),
    S_TURRET_2("turret2"),
    S_HOOD("hood"),
    S_GATE("gate"),
    S_RAMP_1("ramp1"),
    S_RAMP_2("ramp2"),

    D_DISTANCE_1("ds1"),
    D_DISTANCE_2("ds2"),
    D_DISTANCE_3("ds3"),
    D_DISTANCE_4("ds4"),

    I2C_PINPOINT("pinpoint"),

    CAM_TURRET("arducam"),
    CAM_LL("limelight"),

    Q_TURRET("frontRight"),

    A_TURRET("turretAnalog"),

    PWM_LED_1("led1")
}