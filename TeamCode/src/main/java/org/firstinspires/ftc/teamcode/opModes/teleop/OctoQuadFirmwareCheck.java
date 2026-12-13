//package org.firstinspires.ftc.teamcode.opModes.teleop;
//
//import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//@TeleOp(name = "OctoQuad Firmware Check", group = "Diagnostic")
//public class OctoQuadFirmwareCheck extends OpMode {
//
//    private OctoQuad octoquad;
//
//    @Override
//    public void init() {
//        // Replace "octoquad" with the exact name in your Robot Configuration
//        octoquad = hardwareMap.get(OctoQuad.class, "octoquad");
//
//        telemetry.addData("OctoQuad Firmware", octoquad.getFirmwareVersion());
//        telemetry.update();
//    }
//
//    @Override
//    public void loop() {
//        telemetry.addData("OctoQuad Firmware", octoquad.getFirmwareVersion());
//        telemetry.update();
//    }
//}
