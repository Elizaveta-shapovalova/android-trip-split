package com.example.tripsplit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripsplit.R
import com.example.tripsplit.model.Participant
import com.example.tripsplit.ui.theme.Ink
import com.example.tripsplit.ui.theme.MutedInk
import com.example.tripsplit.ui.theme.SoftBorder

@Composable
fun ParticipantSection(
    participants: List<Participant>,
    onAddParticipant: (String) -> Boolean,
    onRemoveParticipant: (Participant) -> Unit
) {
    var newParticipantName by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeading(
            title = stringResource(R.string.participants),
            detail = participants.size.toString()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OutlinedTextField(
                value = newParticipantName,
                onValueChange = { newParticipantName = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.participant_name_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Button(
                onClick = {
                    val name = newParticipantName.trim()
                    if (name.isNotEmpty() && onAddParticipant(name)) {
                        newParticipantName = ""
                    }
                },
                enabled = newParticipantName.isNotBlank(),
                modifier = Modifier.size(54.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("+", fontSize = 27.sp, lineHeight = 27.sp)
            }
        }

        if (participants.isEmpty()) {
            EmptyHint(stringResource(R.string.participant_empty_hint))
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                participants.forEach { participant ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                start = 13.dp,
                                end = 5.dp,
                                top = 5.dp,
                                bottom = 5.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                participant.name,
                                color = Ink,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "×",
                                color = MutedInk,
                                modifier = Modifier
                                    .clickable { onRemoveParticipant(participant) }
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
