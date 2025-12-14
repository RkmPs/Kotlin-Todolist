package com.example.todolist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todolist.R
import com.example.todolist.data.local.entity.Priority
import com.example.todolist.data.local.entity.Task
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TaskItem(
    task: Task,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val priorityColor = when (task.priority) {
        Priority.HIGH -> Color(0xFFE57373)   // merah
        Priority.MEDIUM -> Color(0xFFFFB74D) // oranye
        Priority.LOW -> Color(0xFF2E7D32)    // hijau
    }

    val dateText = task.dueDate?.let {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        formatter.format(Date(it))
    } ?: "No due date"



    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 0.dp, top = 0.dp, end = 2.dp, bottom = 4.dp) // offset ke kanan bawah
            .shadow(
                elevation = 4.dp,
                ambientColor = priorityColor.copy(alpha = 0.5f),
                spotColor = priorityColor.copy(alpha = 0.7f)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
    )  {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text(
                    text = task.title ?: "title",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row() {
                    Icon(
                        painter = painterResource(R.drawable.alarm_24px),
                        tint = Color.Gray,
                        contentDescription = "Priority",
                        modifier = Modifier.width(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                    )
                }
            }

            // Garis kanan
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(priorityColor, RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            )
        }
    }
}
