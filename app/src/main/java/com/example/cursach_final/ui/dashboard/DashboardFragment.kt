package com.example.cursach_final.ui.dashboard

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.NumberPicker
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.example.cursach_final.R
import com.example.cursach_final.databinding.FragmentDashboardBinding
import com.example.cursach_final.viewmodel.CardViewModel
import com.example.cursach_final.viewmodel.CardViewModelFactory
import com.example.cursach_final.data.CardRepository
import com.example.cursach_final.data.AppDatabase
import com.example.cursach_final.data.NewCard
import com.example.cursach_final.ui.notifications.WaterNotification
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CardAdapter
    private val cardItems = mutableListOf<CardItem>()
    private var selectedImageUri: Uri? = null
    private var tempEditCardImagePath: String? = null
    private var tempEditingCardId: Int? = null
    private val selectedCarouselImageUris = mutableListOf<Uri>()

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            requireContext().contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val imagePath = saveImageToInternalStorage(it)

            if (tempEditingCardId != null) {
                tempEditCardImagePath = imagePath
            } else {
                selectedImageUri = it
                Toast.makeText(requireContext(), "Изображение выбрано", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private val carouselImagesPickerLauncher = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris?.let {
            for (uri in it) {
                requireContext().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                selectedCarouselImageUris.add(uri)
            }
            Toast.makeText(requireContext(), "Добавлено в карусель: ${uris.size}", Toast.LENGTH_SHORT).show()
        }
    }
    private val cardViewModel: CardViewModel by activityViewModels {
        CardViewModelFactory(CardRepository(AppDatabase.getDatabase(requireContext()).cardDao()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root = binding.root

        val bottomNav = activity?.findViewById<View>(R.id.navView)
        bottomNav?.visibility = View.VISIBLE
        val bottomFAB = activity?.findViewById<View>(R.id.fab)
        bottomFAB?.visibility = View.VISIBLE

        val tags = listOf("Coleus", "Common Yarrow", "Zinnia")
        val tagRecycler = binding.tagRecyclerView
        tagRecycler.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        tagRecycler.adapter = TagAdapter(tags)

        val recyclerView = binding.cardRecyclerView
        recyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        val offsetInPx = resources.getDimensionPixelSize(R.dimen.card_h_ran)
        recyclerView.addItemDecoration(CardDecoration(offsetInPx))

        adapter = CardAdapter(
            items = cardItems,
            onCardClick = { clickedItem ->
                val bundle = Bundle().apply {
                    putString("title", clickedItem.title)
                    putString("description", clickedItem.description)
                    putStringArrayList("imagePaths", ArrayList(clickedItem.imagePaths))
                    putLong("createdTime", clickedItem.createdTime)
                    putLong("wateringIntervalMinutes", clickedItem.wateringIntervalMinutes)
                }
                findNavController().navigate(R.id.navigation_card_detail, bundle)
            },
            onEditCardClick = { showEditCard(it) },
            onDeleteCardClick = {
                val cardEntity = NewCard(it.id, it.title, it.description, it.lastWateringTime.toString(), it.wateringIntervalMinutes, it.nextWateringTime, imagePaths = it.imagePaths)
                cardViewModel.delete(cardEntity)
            }
        )
        recyclerView.adapter = adapter

        cardViewModel.allCards.observe(viewLifecycleOwner) { cards ->
            cardItems.clear()
            cardItems.addAll(cards.map {
                CardItem(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    imagePath = it.imagePath,
                    createdTime = it.createdTime,
                    wateringIntervalMinutes = it.wateringIntervalMinutes / 60000,
                    nextWateringTime = it.lastWateringTime + it.wateringIntervalMinutes,
                    imagePaths = it.imagePaths
                )
            })
            adapter.notifyDataSetChanged()
        }

        return root
    }

    fun openAddCardFromFAB() {
        showAddCard()
    }

    private fun showAddCard() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.add_card, null)
        val inputTitle = dialogView.findViewById<EditText>(R.id.input_title)
        val inputDescription = dialogView.findViewById<EditText>(R.id.input_description)
        val pickImageButton = dialogView.findViewById<Button>(R.id.input_image)
        val addCarouselImagesButton = dialogView.findViewById<Button>(R.id.addCarouselImagesButton)
        val daysPicker = dialogView.findViewById<NumberPicker>(R.id.daysPicker)
        val hoursPicker = dialogView.findViewById<NumberPicker>(R.id.hoursPicker)
        val minutesPicker = dialogView.findViewById<NumberPicker>(R.id.minutesPicker)

        daysPicker.minValue = 0
        daysPicker.maxValue = 30
        daysPicker.wrapSelectorWheel = true

        hoursPicker.minValue = 0
        hoursPicker.maxValue = 23
        hoursPicker.wrapSelectorWheel = true

        minutesPicker.minValue = 0
        minutesPicker.maxValue = 59
        minutesPicker.wrapSelectorWheel = true

        selectedImageUri = null

        pickImageButton.setOnClickListener {
            imagePickerLauncher.launch(arrayOf("image/*"))
        }
        addCarouselImagesButton.setOnClickListener {
            carouselImagesPickerLauncher.launch(arrayOf("image/*"))
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Добавить карточку")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val title = inputTitle.text.toString()
                val description = inputDescription.text.toString()
                val imagePath = selectedImageUri?.let { saveImageToInternalStorage(it) } ?: ""

                val carouselPaths = selectedCarouselImageUris.map { saveImageToInternalStorage(it) }.toMutableList()
                if (imagePath.isNotEmpty()) {
                    carouselPaths.add(0, imagePath)
                }

                val days = daysPicker.value
                val hours = hoursPicker.value
                val minutes = minutesPicker.value

                val wateringInterval = (days * 24 * 60 * 60 * 1000L) +
                        (hours * 60 * 60 * 1000L) +
                        (minutes * 60 * 1000L)

                val newCard = NewCard(
                    title = title,
                    description = description,
                    imagePath = imagePath,
                    imagePaths = carouselPaths,
                    wateringIntervalMinutes = wateringInterval,
                    lastWateringTime = System.currentTimeMillis()
                )

                cardViewModel.insert(newCard)

                if (wateringInterval > 0) {
                    val workRequest = OneTimeWorkRequestBuilder<WaterNotification>()
                        .setInitialDelay(wateringInterval, TimeUnit.MILLISECONDS)
                        .build()

                    WorkManager.getInstance(requireContext())
                        .enqueue(workRequest)
                }

                selectedCarouselImageUris.clear()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditCard(card: CardItem) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.add_card, null)
        val inputTitle = dialogView.findViewById<EditText>(R.id.input_title)
        val inputDescription = dialogView.findViewById<EditText>(R.id.input_description)
        val inputImageButton = dialogView.findViewById<Button>(R.id.input_image)
        val previewImage = dialogView.findViewById<ImageView>(R.id.preview_image)

        inputTitle.setText(card.title)
        inputDescription.setText(card.description)

        var selectedImagePath = card.imagePaths.firstOrNull() ?: ""

        if (selectedImagePath.isNotEmpty()) {
            Glide.with(requireContext())
                .load(File(selectedImagePath))
                .into(previewImage)
        }

        inputImageButton.setOnClickListener {
            tempEditingCardId = card.id
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Редактировать карточку")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val newTitle = inputTitle.text.toString()
                val newDescription = inputDescription.text.toString()
                val newImage = tempEditCardImagePath ?: selectedImagePath

                cardViewModel.update(
                    NewCard(
                        card.id,
                        newTitle,
                        newDescription,
                        imagePath = newImage,
                        imagePaths = listOf(newImage),
                        wateringIntervalMinutes = card.wateringIntervalMinutes * 60000,
                        lastWateringTime = card.nextWateringTime - (card.wateringIntervalMinutes * 60000)
                    )
                )

                tempEditCardImagePath = null
                tempEditingCardId = null
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun saveImageToInternalStorage(imageUri: Uri): String {
        val inputStream = requireContext().contentResolver.openInputStream(imageUri)
        val fileName = "image_${System.currentTimeMillis()}.jpg"
        val file = File(requireContext().filesDir, fileName)
        val outputStream = FileOutputStream(file)

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return file.absolutePath
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
