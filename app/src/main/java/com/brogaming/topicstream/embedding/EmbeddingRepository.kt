package com.brogaming.tsagent.embedding


import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Singleton
class EmbeddingRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val env = OrtEnvironment.getEnvironment()

    private val session: OrtSession by lazy {
        val file = File(context.filesDir, "model_qint8_arm64.onnx")
        if (!file.exists()) {
            context.assets.open("model_qint8_arm64.onnx").use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        env.createSession(file.absolutePath) // load from file
    }

    private val tokenizer = TextTokenizer(context)

    suspend fun embedVideoText(
        title: String?,
        desc: String?,
        transcript: String?
    ): List<Float> = withContext(Dispatchers.Default) {

        val allText = listOfNotNull(title, desc, transcript)
            .joinToString(" ")
            .trim()

        val maxLen = 512
        val inputIds = tokenizer.encode(allText, maxLen)

        // attention_mask: 1 for tokens, 0 for padding
        val attentionMask = inputIds.map { if (it != 0L) 1L else 0L }.toLongArray()

        // token_type_ids: 0 for single-sentence input
        val tokenTypeIds = LongArray(inputIds.size) { 0L }

        val inputs = mapOf(
            "input_ids" to OnnxTensor.createTensor(env, arrayOf(inputIds)),
            "attention_mask" to OnnxTensor.createTensor(env, arrayOf(attentionMask)),
            "token_type_ids" to OnnxTensor.createTensor(env, arrayOf(tokenTypeIds))
        )

        val out = session.run(inputs)

        // ONNX output is float[][][], get the first batch and pooled embedding
        val rawOutput = out[0].value
        val vector: FloatArray = when (rawOutput) {
            is Array<*> -> {
                if (rawOutput.isNotEmpty() && rawOutput[0] is Array<*>) {
                    val firstBatch = rawOutput[0] as Array<*>
                    if (firstBatch.isNotEmpty() && firstBatch[0] is FloatArray) {
                        firstBatch[0] as FloatArray
                    } else (firstBatch[0] as? FloatArray) ?: FloatArray(384)
                } else FloatArray(384)
            }
            else -> FloatArray(384)
        }

        return@withContext vector.toList()
    }
}
