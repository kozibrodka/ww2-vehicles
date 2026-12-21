package net.kozibrodka.ww2.properties;

import net.kozibrodka.ww2.entity.SeatEnum;

public class PassengerSeatData {

    public PassengerSeatData(int nr, int x, int y, int z, SeatEnum seatE){
        number = nr;
        offSetX = -x / 100.0D; ///aplikacja minusów dla prawidłowej logiki osi X, Z.
        offSetY = y / 100.0D;
        offSetZ = -z / 100.0D;
        seatEnum = seatE;
    }

    public double offSetX;
    public double offSetY;
    public double offSetZ;
    public int number;
    public SeatEnum seatEnum;
}
