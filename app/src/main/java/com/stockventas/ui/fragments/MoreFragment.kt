package com.stockventas.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.ui.analytics.AnalyticsActivity
import com.stockventas.ui.backup.BackupActivity
import com.stockventas.ui.cashregister.CashRegisterActivity
import com.stockventas.ui.reports.ReportActivity
import com.stockventas.ui.returns.ReturnActivity
import com.stockventas.ui.users.UsersActivity

class MoreFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_more, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners(view)
    }
    
    private fun setupClickListeners(view: View) {
        view.findViewById<MaterialCardView>(R.id.cardMoreAnalytics)?.setOnClickListener {
            startActivity(Intent(requireContext(), AnalyticsActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardMoreReports)?.setOnClickListener {
            startActivity(Intent(requireContext(), ReportActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardMoreReturns)?.setOnClickListener {
            startActivity(Intent(requireContext(), ReturnActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardMoreCash)?.setOnClickListener {
            startActivity(Intent(requireContext(), CashRegisterActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardMoreBackups)?.setOnClickListener {
            startActivity(Intent(requireContext(), BackupActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardMoreUsers)?.setOnClickListener {
            startActivity(Intent(requireContext(), UsersActivity::class.java))
        }
    }
}
