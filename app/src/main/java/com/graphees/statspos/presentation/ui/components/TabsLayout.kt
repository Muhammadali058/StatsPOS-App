package com.graphees.statspos.presentation.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TabLayout(
    pagerState: PagerState,
    tabs: List<String>,
) {
    val scope = rememberCoroutineScope()
    
    SecondaryTabRow (
        selectedTabIndex = pagerState.currentPage,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier
                    .tabIndicatorOffset(
                        selectedTabIndex = pagerState.currentPage,
                        matchContentSize = false
                    ),
                width = Dp.Unspecified,
                height = 2.dp
            )
        },
        divider = {
            AppHorizontalDivider()
        },
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
//                modifier = Modifier
//                    .height(34.dp),
                selected = pagerState.currentPage == index,
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },
                text = {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

@Composable
fun SegmentedTabsLayout(
    modifier:Modifier = Modifier,
    pagerState: PagerState,
    tabs: List<String>,
    showDivider: Boolean = true,
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
//            .background(MaterialTheme.colorScheme.background)
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
            ,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, title ->

                val selected = pagerState.currentPage == index

                val backgroundColor by animateColorAsState(
                    targetValue = if (selected)
                        MaterialTheme.colorScheme.primary
                    else
                        Color.Transparent,
                    label = "tabBackground"
                )

                val textColor by animateColorAsState(
                    targetValue = if (selected)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer,
                    label = "tabText"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
//                        .clip(RoundedCornerShape(8.dp))
                        .clip(CircleShape)
                        .background(backgroundColor)
                        .clickable {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (selected)
                            FontWeight.SemiBold
                        else
                            FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }

        if(showDivider) {
            AppHorizontalDivider()
        }
    }
}


@Composable
fun SegmentedTabsLayoutScrollable(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    tabs: List<String>,
    showDivider: Boolean = true,
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ){
        LazyRow (
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
//            horizontalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            itemsIndexed(tabs) { index, title ->
                val selected = pagerState.currentPage == index

                val backgroundColor by animateColorAsState(
                    targetValue = if (selected)
                        MaterialTheme.colorScheme.primary
                    else
                        Color.Transparent,
                    label = "tabBackground"
                )

                val textColor by animateColorAsState(
                    targetValue = if (selected)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer,
                    label = "tabText"
                )

                Box(
                    modifier = Modifier
                        .height(34.dp)
//                        .clip(RoundedCornerShape(8.dp))
                        .clip(CircleShape)
                        .background(backgroundColor)
                        .clickable {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier
                            .padding(horizontal = 10.dp),
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (selected)
                            FontWeight.SemiBold
                        else
                            FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }

        if(showDivider) {
            AppHorizontalDivider()
        }
    }
}