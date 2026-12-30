package fr.rjayez.supersmashcalorie.app.data.scan

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.mlkit.vision.common.InputImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CodeBarresAnalyzerInstrumentedTest {
    private val gauche = mapOf(
        '0' to "0001101", '1' to "0011001", '2' to "0010011", '3' to "0111101", '4' to "0100011",
        '5' to "0110001", '6' to "0101111", '7' to "0111011", '8' to "0110111", '9' to "0001011",
    )
    private val gaucheInverse = mapOf(
        '0' to "0100111", '1' to "0110011", '2' to "0011011", '3' to "0100001", '4' to "0011101",
        '5' to "0111001", '6' to "0000101", '7' to "0010001", '8' to "0001001", '9' to "0010111",
    )
    private val droite = mapOf(
        '0' to "1110010", '1' to "1100110", '2' to "1101100", '3' to "1000010", '4' to "1011100",
        '5' to "1001110", '6' to "1010000", '7' to "1000100", '8' to "1001000", '9' to "1110100",
    )
    private val parites = mapOf(
        '0' to "LLLLLL", '1' to "LLGLGG", '2' to "LLGGLG", '3' to "LLGGGL", '4' to "LGLLGG",
        '5' to "LGGLLG", '6' to "LGGGLL", '7' to "LGLGLG", '8' to "LGLGGL", '9' to "LGGLGL",
    )

    @Test
    fun l_analyseur_décode_un_EAN_13() {
        val bitmap = ean13("3017620422003")

        assertEquals("3017620422003", CodeBarresAnalyzer().lire(InputImage.fromBitmap(bitmap, 0)))
    }

    @Test
    fun l_analyseur_décode_un_EAN_8() {
        val bitmap = ean8("96385074")

        assertEquals("96385074", CodeBarresAnalyzer().lire(InputImage.fromBitmap(bitmap, 0)))
    }

    @Test
    fun l_analyseur_ignore_une_image_sans_code_barres() {
        val bitmap = Bitmap.createBitmap(240, 120, Bitmap.Config.ARGB_8888)

        assertNull(CodeBarresAnalyzer().lire(InputImage.fromBitmap(bitmap, 0)))
    }

    private fun ean13(code: String): Bitmap {
        val chiffres = code.toList()
        val parite = parites.getValue(chiffres.first())
        val bits = buildString {
            append("101")
            for (index in 0 until 6) {
                val chiffre = chiffres[index + 1]
                append(if (parite[index] == 'G') gaucheInverse.getValue(chiffre) else gauche.getValue(chiffre))
            }
            append("01010")
            for (index in 7 until 13) {
                append(droite.getValue(chiffres[index]))
            }
            append("101")
        }
        return dessiner(bits)
    }

    private fun ean8(code: String): Bitmap {
        val chiffres = code.toList()
        val bits = buildString {
            append("101")
            for (index in 0 until 4) append(gauche.getValue(chiffres[index]))
            append("01010")
            for (index in 4 until 8) append(droite.getValue(chiffres[index]))
            append("101")
        }
        return dessiner(bits)
    }

    private fun dessiner(bits: String): Bitmap {
        val module = 8
        val marge = 11 * module
        val largeur = bits.length * module + 2 * marge
        val hauteur = 400
        val bitmap = Bitmap.createBitmap(largeur, hauteur, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
        bits.forEachIndexed { index, bit ->
            if (bit == '1') {
                val x = marge + index * module
                canvas.drawRect(x.toFloat(), 0f, (x + module).toFloat(), hauteur.toFloat(), paint)
            }
        }
        return bitmap
    }
}
