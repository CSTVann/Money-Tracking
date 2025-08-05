package com.example.moneytracking

import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.RequiresApi
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import android.util.Log
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CategoriesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class CategoriesFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var categoryAdapter: CategoryAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }


    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_categories, container, false)

        val recyclerView: RecyclerView = view.findViewById(R.id.categoryRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://f074-2a09-bac1-3ca0-00-17-334.ngrok-free.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val categoryService = retrofit.create(CategoryService::class.java)

        categoryService.getCategories().enqueue(object : Callback<List<Category>> {
            override fun onResponse(call: Call<List<Category>>, response: Response<List<Category>>) {
                if (response.isSuccessful) {
                    val categories = response.body()
                    // Set the adapter for RecyclerView
                    categoryAdapter = CategoryAdapter(categories ?: emptyList())
                    recyclerView.adapter = categoryAdapter
                } else {
                    Log.e("CategoriesFragment", "Error fetching categories: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<List<Category>>, t: Throwable) {
                Log.e("CategoriesFragment", "Failure: ${t.message}")
            }
        })
//


        //toggle buttons
        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroup)
        val expenseButton = view.findViewById<MaterialButton>(R.id.expenseButton)
        val incomeButton = view.findViewById<MaterialButton>(R.id.incomeButton)

        val customFont = resources.getFont(R.font.abhaya_libre_family)



        toggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            when (checkedId) {
                R.id.expenseButton -> {
                    if (isChecked) {
                        expenseButton.setBackgroundColor(resources.getColor(R.color.md_theme_secondaryContainer)) // selected color
                        expenseButton.setTypeface(customFont, Typeface.BOLD) // bold text
                        incomeButton.setBackgroundColor(resources.getColor(R.color.md_theme_background)) // unselected color
                        incomeButton.setTypeface(customFont, Typeface.NORMAL) // normal text
                    }
                }
                R.id.incomeButton -> {
                    if (isChecked) {
                        incomeButton.setBackgroundColor(resources.getColor(R.color.md_theme_secondaryContainer)) // selected color
                        incomeButton.setTypeface(customFont, Typeface.BOLD) // bold text
                        expenseButton.setBackgroundColor(resources.getColor(R.color.md_theme_background)) // unselected color
                        expenseButton.setTypeface(customFont, Typeface.NORMAL) // normal text
                    }
                }
            }
        }


//        val recyclerView: RecyclerView = view.findViewById(R.id.categoryRecyclerView)
//        recyclerView.layoutManager = LinearLayoutManager(context)


        // Add New Category button
        val AddCategoryButton = view.findViewById<LinearLayout>(R.id.new_category_button)
        AddCategoryButton.setOnClickListener {
            // Hide the navigation bar
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            // navigate to NewCategoryFragment
            findNavController().navigate(R.id.addCategoryFragment)
        }

        return view

        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_categories, container, false)
    }

    override fun onResume() {
        super.onResume()
        // Show the navigation bar
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment CategoriesFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            CategoriesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}