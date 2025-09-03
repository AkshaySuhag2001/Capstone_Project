Feature: Search
  Background:
    Given user is on login
    When login default
    Then home visible

  Scenario: Open existing patient from search
    When open search
    And search "Sharon Venicia" and open
    Then details header has "Sharon Venicia"
