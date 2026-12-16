package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ResumeMakerScreen() {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Android Developer") }
    var skills by remember { mutableStateOf("") }
    var projects by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }

    val roles = listOf("Android Developer", "Web Developer", "Data Analyst", "UI/UX Designer")

    // ATS Logic - Role ki tagga keywords check
    val roleKeywords = when (role) {
        "Android Developer" -> listOf("Kotlin", "Jetpack Compose", "Android", "Firebase", "MVVM", "Room")
        "Web Developer" -> listOf("HTML", "CSS", "JavaScript", "React", "Node", "API")
        "Data Analyst" -> listOf("Python", "SQL", "Excel", "Power BI", "Pandas", "Tableau")
        else -> listOf("Figma", "UI", "UX", "Wireframe", "Prototype", "User Research")
    }
    val combinedText = "$skills $projects $experience"
    val found = roleKeywords.filter { combinedText.contains(it, ignoreCase = true) }
    val missing = roleKeywords.filterNot { combinedText.contains(it, ignoreCase = true) }
    val atsScore = if (showResult) {
        var score = 40
        if (name.isNotBlank()) score += 10
        if (skills.isNotBlank()) score += 10
        if (projects.isNotBlank()) score += 10
        if (experience.isNotBlank()) score += 10
        score += (found.size * 20 / roleKeywords.size)
        score.coerceAtMost(100)
    } else 0
    val scoreColor = when {
        atsScore >= 80 -> Color(0xFF2E7D32)
        atsScore >= 60 -> Color(0xFFEF6C00)
        else -> Color(0xFFC62828)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("📄 Resume Maker", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Role ki tagga ATS Resume ready chey", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Text("Select Role", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                roles.chunked(2).forEach { rowRoles ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowRoles.forEach { r ->
                            OutlinedButton(
                                onClick = { role = r; showResult = false },
                                modifier = Modifier.weight(1f)
                            ) { Text(r, maxLines = 1) }
                        }
                    }
                }
            }
            Text("Selected: $role", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        item {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills - comma tho - ex: Kotlin, Firebase") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        }
        item {
            OutlinedTextField(value = projects, onValueChange = { projects = it }, label = { Text("Projects - ex: SkillMap App with Compose") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        item {
            OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience / Internship") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        }
        item {
            Button(onClick = { showResult = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Check ATS Score →")
            }
        }
        if (showResult) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ATS Score", fontWeight = FontWeight.Bold)
                            Text("$atsScore / 100", fontWeight = FontWeight.Bold, color = scoreColor)
                        }
                        LinearProgressIndicator(progress = { atsScore / 100f }, color = scoreColor, modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)))
                        Text(if (atsScore >= 80) "🔥 Excellent! Ee resume ATS lo pass avuthundi!" else if (atsScore >= 60) "👍 Good! Konni keywords add chesthe super!" else "⚠️ Low! Keywords add chey!", style = MaterialTheme.typography.bodyMedium)
                        if (found.isNotEmpty()) {
                            Text("✅ Found Keywords: ${found.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (missing.isNotEmpty()) {
                            Text("❌ Missing Keywords: ${missing.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC62828))
                            Text("Tip: Missing words ni Skills / Projects lo add chey, score perigipothundi!", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("📋 Resume Preview", fontWeight = FontWeight.Bold)
                        Text(name.ifBlank { "Your Name" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(role, color = MaterialTheme.colorScheme.primary)
                        Text("Skills: ${skills.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                        Text("Projects: ${projects.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                        Text("Experience: ${experience.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}