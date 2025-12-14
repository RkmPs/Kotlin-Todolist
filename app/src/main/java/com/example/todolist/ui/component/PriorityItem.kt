package com.example.todolist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todolist.data.local.entity.Priority

@Composable
fun PriorityItem(
    title: String,
    priority: Priority,
    modifier: Modifier = Modifier,
) {
    val priorityColor = when (priority) {
        Priority.HIGH -> Color(0xFFE57373)   // merah
        Priority.MEDIUM -> Color(0xFFFFB74D) // oranye
        Priority.LOW -> Color(0xFF81C784)    // hijau
    }

    Column(
        modifier = modifier
            .padding(vertical = 2.dp, horizontal = 16.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(2.5f),
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(Modifier.width(4.dp))

            Row(
                modifier = Modifier
                    .weight(7.5f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // CHIP
                Text(
                    text = priority.name,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .padding(end = 8.dp)
                        .background(
                            color = priorityColor,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
