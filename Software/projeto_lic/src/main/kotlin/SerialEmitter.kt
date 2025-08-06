
import SerialEmitter.init
import SerialEmitter.send
import kotlin.math.pow

object SerialEmitter { // Envia tramas para os diferentes módulos Serial Receiver.

    enum class Destination {DISPENSER, LCD}

    fun SCLK_On() = HAL.setBits(0x20)
    fun SCLK_Off() = HAL.clrBits(0x20)
    fun SDX_On() = HAL.setBits(0x01)
    fun SDX_Off() = HAL.clrBits(0x01)
    var busy = 0x10

    // Inicia a classe
    fun init() {
        HAL.init()
        SCLK_Off()
        SDX_On()
    }
        //Envia uma trama para o SerialReceiver identificando o destino em addr e os bits de dados em ‘data’.
    fun send(addr: Destination, data: Int) {
            val two = 2.0
            var bits1: Int
            var bits2 = 0
            var xpto=0
            while (isBusy()){
            }
            SDX_Off()
            if (addr == Destination.DISPENSER) {
                SDX_Off()
                    bits1 = 4
                    bits2 = bits1
            } else {
                    //HAL.setBits(KBD.DVAL)
                    xpto++
                    bits1 = 5
                    SDX_On()
                    bits2 = bits1
            }
            while (bits1 != 0) {
                    SCLK_On()
                if (data.and(two.pow(bits2 - bits1).toInt()) == 0)
                        SDX_Off()
                else {
                    SDX_On()
                    xpto++
                }
                SCLK_Off()
                bits1--
            }
            SCLK_On()
            if ((xpto)%2== 0) SDX_On() else SDX_Off()

            SCLK_Off()
            SCLK_On()
            SDX_On()
            SCLK_Off()



    }
        //Retorna true se o canal série estiver ocupado
    fun isBusy():Boolean = HAL.isBit(busy)
}

fun main(args: Array<String>) {
    init()
    send(SerialEmitter.Destination.LCD, 0x00)//010001010
}