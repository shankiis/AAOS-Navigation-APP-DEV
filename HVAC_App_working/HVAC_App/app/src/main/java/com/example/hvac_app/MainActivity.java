package com.example.hvac_app;

import android.car.Car;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Car car;
    private CarPropertyManager carPropertyManager;

    //////////////////////////////////////
    // AREA IDS
    //////////////////////////////////////

    private static final int GLOBAL_AREA = 0x1;
    private static final int LEFT_TEMP_AREA = 0x1;
    private static final int RIGHT_TEMP_AREA = 0x4;

    //////////////////////////////////////
    // UI
    //////////////////////////////////////

    private TextView txtPower;
    private TextView txtAc;
    private TextView txtFanSpeed;
    private TextView txtFanDirection;
    private TextView txtLeftTemp;
    private TextView txtRightTemp;
    private TextView txtAuto;
    private TextView txtRecirc;
    private TextView txtDefroster;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        //////////////////////////////////////
        // UI INIT
        //////////////////////////////////////

        txtPower = findViewById(R.id.txtPower);
        txtAc = findViewById(R.id.txtAcStatus);
        txtFanSpeed = findViewById(R.id.txtFanSpeed);
        txtFanDirection = findViewById(R.id.txtFanDirection);
        txtLeftTemp = findViewById(R.id.txtLeftTemp);
        txtRightTemp = findViewById(R.id.txtRightTemp);
        txtAuto = findViewById(R.id.txtAuto);
        txtRecirc = findViewById(R.id.txtRecirc);
        txtDefroster = findViewById(R.id.txtDefroster);

        //////////////////////////////////////
        // CAR INIT
        //////////////////////////////////////

        car = Car.createCar(this);

        carPropertyManager =
                (CarPropertyManager)
                        car.getCarManager(
                                Car.PROPERTY_SERVICE
                        );

        //////////////////////////////////////
        // INITIAL VALUES
        //////////////////////////////////////

        readInitialValues();

        //////////////////////////////////////
        // START LISTENING
        //////////////////////////////////////

        registerCallbacks();
    }

    //////////////////////////////////////
    // INITIAL READ
    //////////////////////////////////////

    private void readInitialValues() {

        try {

            Boolean power =
                    (Boolean) carPropertyManager.getProperty(
                            Boolean.class,
                            VehiclePropertyIds.HVAC_POWER_ON,
                            GLOBAL_AREA
                    ).getValue();

            txtPower.setText(
                    "POWER : " + power
            );

        } catch (Exception e) {

            txtPower.setText(e.toString());
        }

        try {

            Boolean ac =
                    (Boolean) carPropertyManager.getProperty(
                            Boolean.class,
                            VehiclePropertyIds.HVAC_AC_ON,
                            GLOBAL_AREA
                    ).getValue();

            txtAc.setText(
                    "AC : " + ac
            );

        } catch (Exception e) {

            txtAc.setText(e.toString());
        }

        try {

            Integer fan =
                    (Integer) carPropertyManager.getProperty(
                            Integer.class,
                            VehiclePropertyIds.HVAC_FAN_SPEED,
                            GLOBAL_AREA
                    ).getValue();

            txtFanSpeed.setText(
                    "FAN SPEED : " + fan
            );

        } catch (Exception e) {

            txtFanSpeed.setText(e.toString());
        }

        try {

            Integer direction =
                    (Integer) carPropertyManager.getProperty(
                            Integer.class,
                            VehiclePropertyIds.HVAC_FAN_DIRECTION,
                            GLOBAL_AREA
                    ).getValue();

            txtFanDirection.setText(
                    "DIRECTION : " + direction
            );

        } catch (Exception e) {

            txtFanDirection.setText(e.toString());
        }

        try {

            Float leftTemp =
                    (Float) carPropertyManager.getProperty(
                            Float.class,
                            VehiclePropertyIds.HVAC_TEMPERATURE_SET,
                            LEFT_TEMP_AREA
                    ).getValue();

            txtLeftTemp.setText(
                    "LEFT TEMP : " + leftTemp
            );

        } catch (Exception e) {

            txtLeftTemp.setText(e.toString());
        }

        try {

            Float rightTemp =
                    (Float) carPropertyManager.getProperty(
                            Float.class,
                            VehiclePropertyIds.HVAC_TEMPERATURE_SET,
                            RIGHT_TEMP_AREA
                    ).getValue();

            txtRightTemp.setText(
                    "RIGHT TEMP : " + rightTemp
            );

        } catch (Exception e) {

            txtRightTemp.setText(e.toString());
        }
    }

    //////////////////////////////////////
    // CALLBACK
    //////////////////////////////////////

    private final CarPropertyManager.CarPropertyEventCallback
            hvacCallback =
            new CarPropertyManager.CarPropertyEventCallback() {

                @Override
                public void onChangeEvent(CarPropertyValue value) {

                    int propertyId = value.getPropertyId();

                    int areaId = value.getAreaId();

                    runOnUiThread(() -> {

                        switch (propertyId) {

                            //////////////////////////////////////
                            // POWER
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_POWER_ON:

                                Boolean power =
                                        (Boolean) value.getValue();

                                txtPower.setText(
                                        "POWER : " + power
                                );

                                break;

                            //////////////////////////////////////
                            // AC
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_AC_ON:

                                Boolean ac =
                                        (Boolean) value.getValue();

                                txtAc.setText(
                                        "AC : " + ac
                                );

                                break;

                            //////////////////////////////////////
                            // FAN SPEED
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_FAN_SPEED:

                                Integer fan =
                                        (Integer) value.getValue();

                                txtFanSpeed.setText(
                                        "FAN SPEED : " + fan
                                );

                                break;

                            //////////////////////////////////////
                            // FAN DIRECTION
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_FAN_DIRECTION:

                                Integer direction =
                                        (Integer) value.getValue();

                                txtFanDirection.setText(
                                        "DIRECTION : " + direction
                                );

                                break;

                            //////////////////////////////////////
                            // TEMPERATURE
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_TEMPERATURE_SET:

                                Float temp =
                                        (Float) value.getValue();

                                if (areaId == LEFT_TEMP_AREA) {

                                    txtLeftTemp.setText(
                                            "LEFT TEMP : " + temp
                                    );

                                } else if (areaId ==
                                        RIGHT_TEMP_AREA) {

                                    txtRightTemp.setText(
                                            "RIGHT TEMP : " + temp
                                    );
                                }

                                break;

                            //////////////////////////////////////
                            // AUTO
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_AUTO_ON:

                                Boolean auto =
                                        (Boolean) value.getValue();

                                txtAuto.setText(
                                        "AUTO : " + auto
                                );

                                break;

                            //////////////////////////////////////
                            // RECIRC
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_RECIRC_ON:

                                Boolean recirc =
                                        (Boolean) value.getValue();

                                txtRecirc.setText(
                                        "RECIRC : " + recirc
                                );

                                break;

                            //////////////////////////////////////
                            // DEFROSTER
                            //////////////////////////////////////

                            case VehiclePropertyIds.HVAC_DEFROSTER:

                                Boolean defrost =
                                        (Boolean) value.getValue();

                                txtDefroster.setText(
                                        "DEFROSTER : " + defrost
                                );

                                break;
                        }
                    });
                }

                @Override
                public void onErrorEvent(
                        int propertyId,
                        int areaId
                ) {

                }
            };

    //////////////////////////////////////
    // REGISTER CALLBACKS
    //////////////////////////////////////

    private void registerCallbacks() {

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_POWER_ON,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_AC_ON,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_FAN_SPEED,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_FAN_DIRECTION,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_TEMPERATURE_SET,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_AUTO_ON,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_RECIRC_ON,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );

        carPropertyManager.registerCallback(
                hvacCallback,
                VehiclePropertyIds.HVAC_DEFROSTER,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
        );
    }

    //////////////////////////////////////
    // CLEANUP
    //////////////////////////////////////

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (carPropertyManager != null) {

            carPropertyManager.unregisterCallback(
                    hvacCallback
            );
        }
    }
}