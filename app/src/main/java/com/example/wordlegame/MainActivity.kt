package com.example.wordlegame

import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt

class MainActivity : AppCompatActivity() {

    // maximum number of guesses
    val maxGuesses = 3

    // word randomly selected
    var wordToGuess = FourLetterWordList.getRandomFourLetterWord()

    // user guess count
    var numberOfGuesses = 0

    // user streak
    var streak = 0

    lateinit var guessEditText: EditText
    lateinit var submitButton: Button
    lateinit var resetButton: Button
    lateinit var errorTextView: TextView
    lateinit var resultMessageTextView: TextView
    lateinit var streakTextView: TextView
    lateinit var guessesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // connect variables to layout
        guessEditText = findViewById(R.id.guessEditText)
        submitButton = findViewById(R.id.submitButton)
        resetButton = findViewById(R.id.resetButton)
        errorTextView = findViewById(R.id.errorTextView)
        resultMessageTextView = findViewById(R.id.resultMessageTextView)
        streakTextView = findViewById(R.id.streakTextView)
        guessesContainer = findViewById(R.id.guessesContainer)

        // runs checkAnswer when submit button is pressed
        submitButton.setOnClickListener {
            checkAnswer()
        }

        // runs resetGame when reset button pressed
        resetButton.setOnClickListener {
            resetGame()
        }
    }

    // checks user input
    fun checkAnswer() {

        // match case
        val guess = guessEditText.text.toString().trim().uppercase()

        // check if guess is valid
        if (guess.length != 4) {
            errorTextView.text = getString(R.string.error_wrong_length)
            errorTextView.visibility = View.VISIBLE
            return
        }

        var isAllLetters = true
        for (letter in guess) {
            if (!letter.isLetter()) {
                isAllLetters = false
            }
        }
        if (!isAllLetters) {
            errorTextView.text = getString(R.string.error_not_letters)
            errorTextView.visibility = View.VISIBLE
            return
        }

        errorTextView.visibility = View.GONE

        // check which letters are correct
        val resultString = checkGuess(guess)

        // add to guess counter
        numberOfGuesses += 1

        // add colors to guess
        showGuessOnScreen(guess, resultString)

        guessEditText.text.clear()

        // check if user correctly guessed
        if (guess == wordToGuess) {
            // correct
            streak += 1
            streakTextView.text = getString(R.string.streak_label, streak)

            resultMessageTextView.text = getString(R.string.win_message, wordToGuess)
            resultMessageTextView.setBackgroundColor("#4CAF50".toColorInt())
            resultMessageTextView.setTextColor(Color.WHITE)
            resultMessageTextView.visibility = View.VISIBLE

            // end guessing
            submitButton.isEnabled = false
            guessEditText.isEnabled = false

        } else if (numberOfGuesses >= maxGuesses) {
            // user hit max guesses
            streak = 0
            streakTextView.text = getString(R.string.streak_label, streak)

            resultMessageTextView.text = getString(R.string.lose_message, wordToGuess)
            resultMessageTextView.setBackgroundColor("#9E9E9E".toColorInt())
            resultMessageTextView.setTextColor(Color.WHITE)
            resultMessageTextView.visibility = View.VISIBLE

            // stop further guessing
            submitButton.isEnabled = false
            guessEditText.isEnabled = false
        }
    }

    // resets game
    fun resetGame() {
        wordToGuess = FourLetterWordList.getRandomFourLetterWord()
        numberOfGuesses = 0

        // resets old guesses
        guessesContainer.removeAllViews()

        // clear text box and allow guessing
        guessEditText.text.clear()
        guessEditText.isEnabled = true
        submitButton.isEnabled = true

        // hide previous texts
        errorTextView.visibility = View.GONE
        resultMessageTextView.visibility = View.GONE
    }

    // text color
    fun showGuessOnScreen(guess: String, result: String) {

        // spaces each letter for individual colors
        var displayText = ""
        for ((i, letter) in guess.withIndex()) {
            displayText += letter
            if (i != guess.length - 1) {
                displayText += " "
            }
        }

        val spannableText = SpannableString(displayText)

        // parse each letter and color based on whether it's correct or not
        for (i in result.indices) {
            val color = when (result[i]) {
                'O' -> "#008000".toColorInt() // green for correct letter and spot
                '+' -> "#E0E000".toColorInt() // yellow for correct letter, wrong spot
                else -> "#808080".toColorInt() // gray for incorrect guess
            }

            val startPosition = i * 2
            val endPosition = startPosition + 1

            spannableText.setSpan(
                BackgroundColorSpan(color),
                startPosition,
                endPosition,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannableText.setSpan(
                ForegroundColorSpan(Color.WHITE),
                startPosition,
                endPosition,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        // Make a new TextView to show this guess and add it to our container
        val newTextView = TextView(this)
        newTextView.text = spannableText
        newTextView.textSize = 22f
        newTextView.setPadding(8, 8, 8, 8)

        guessesContainer.addView(newTextView)
    }

    /**
     * Parameters / Fields:
     *   wordToGuess : String - target word
     *   guess : String - what the user entered as their guess
     *
     * Returns a String of 'O', '+', and 'X', where:
     *   'O' represents the right letter in the right place
     *   '+' represents the right letter in the wrong place
     *   'X' represents a letter not in the target word
     */
    private fun checkGuess(guess: String): String {
        var result = ""
        for (i in 0..3) {
            if (guess[i] == wordToGuess[i]) {
                result += "O"
            } else if (guess[i] in wordToGuess) {
                result += "+"
            } else {
                result += "X"
            }
        }
        return result
    }
}